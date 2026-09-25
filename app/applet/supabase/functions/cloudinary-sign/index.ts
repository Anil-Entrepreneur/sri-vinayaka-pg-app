import { serve } from "https://deno.land/std@0.168.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2.38.4";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers":
    "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
  "Content-Type": "application/json",
};

function jsonResponse(body: unknown, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: corsHeaders,
  });
}

function normalize(value: unknown): string {
  return String(value ?? "").trim().toLowerCase();
}

function safePathSegment(value: string): string {
  return value.replace(/[^A-Za-z0-9._-]/g, "_").slice(0, 100);
}

async function generateSha1(input: string): Promise<string> {
  const data = new TextEncoder().encode(input);

  const hashBuffer = await crypto.subtle.digest("SHA-1", data);

  return Array.from(new Uint8Array(hashBuffer))
    .map((b) => b.toString(16).padStart(2, "0"))
    .join("");
}

serve(async (req: Request) => {
  // ------------------------------------------------------------
  // CORS
  // ------------------------------------------------------------
  if (req.method === "OPTIONS") {
    return new Response("ok", {
      headers: {
        "Access-Control-Allow-Origin": "*",
        "Access-Control-Allow-Headers":
          "authorization, x-client-info, apikey, content-type",
        "Access-Control-Allow-Methods": "POST, OPTIONS",
      },
    });
  }

  if (req.method !== "POST") {
    return jsonResponse(
      {
        success: false,
        error: "Method Not Allowed. Use POST.",
      },
      405,
    );
  }

  try {
    // ------------------------------------------------------------
    // 1. CLOUDINARY SERVER SECRETS
    // ------------------------------------------------------------
    const cloudName = Deno.env.get("CLOUDINARY_CLOUD_NAME");
    const apiKey = Deno.env.get("CLOUDINARY_API_KEY");
    const apiSecret = Deno.env.get("CLOUDINARY_API_SECRET");

    if (!cloudName || !apiKey || !apiSecret) {
      console.error("Cloudinary server configuration is incomplete.");

      return jsonResponse(
        {
          success: false,
          error: "Server configuration error.",
        },
        500,
      );
    }

    // ------------------------------------------------------------
    // 2. SUPABASE ENVIRONMENT
    // ------------------------------------------------------------
    const supabaseUrl = Deno.env.get("SUPABASE_URL");
    const supabaseAnonKey = Deno.env.get("SUPABASE_ANON_KEY");
    const supabaseServiceRoleKey = Deno.env.get(
      "SUPABASE_SERVICE_ROLE_KEY",
    );

    if (!supabaseUrl || !supabaseAnonKey) {
      console.error("Supabase URL or anon key is missing.");

      return jsonResponse(
        {
          success: false,
          error: "Supabase server configuration is incomplete.",
        },
        500,
      );
    }

    /*
     * The service role key is used ONLY server-side for checking
     * existing database records.
     *
     * It is NEVER returned to Android.
     */
    if (!supabaseServiceRoleKey) {
      console.error("SUPABASE_SERVICE_ROLE_KEY is missing.");

      return jsonResponse(
        {
          success: false,
          error: "Server configuration error.",
        },
        500,
      );
    }

    // ------------------------------------------------------------
    // 3. AUTHENTICATION
    // ------------------------------------------------------------
    const authHeader = req.headers.get("Authorization") ?? "";

    if (!authHeader.startsWith("Bearer ")) {
      return jsonResponse(
        {
          success: false,
          error: "Unauthorized: Bearer token required.",
        },
        401,
      );
    }

    const token = authHeader.substring("Bearer ".length).trim();

    if (!token) {
      return jsonResponse(
        {
          success: false,
          error: "Unauthorized: Empty authentication token.",
        },
        401,
      );
    }

    // Client used only to validate the user's JWT.
    const authClient = createClient(supabaseUrl, supabaseAnonKey, {
      auth: {
        persistSession: false,
        autoRefreshToken: false,
      },
    });

    const {
      data: { user },
      error: authError,
    } = await authClient.auth.getUser(token);

    if (authError || !user) {
      console.error(
        "Authentication failed:",
        authError?.message ?? "No user",
      );

      return jsonResponse(
        {
          success: false,
          error: "Unauthorized: Invalid or expired authentication token.",
        },
        401,
      );
    }

    // ------------------------------------------------------------
    // 4. SERVER DATABASE CLIENT
    // ------------------------------------------------------------
    const serviceClient = createClient(
      supabaseUrl,
      supabaseServiceRoleKey,
      {
        auth: {
          persistSession: false,
          autoRefreshToken: false,
        },
      },
    );

    // ------------------------------------------------------------
    // 5. PARSE REQUEST
    // ------------------------------------------------------------
    let body: Record<string, unknown>;

    try {
      body = await req.json();
    } catch {
      return jsonResponse(
        {
          success: false,
          error: "Bad Request: Invalid JSON body.",
        },
        400,
      );
    }

    const requestedStudentId = String(
      body.student_id ?? body.studentId ?? "",
    ).trim();

    const paymentId = String(
      body.payment_id ?? body.paymentId ?? "",
    ).trim();

    if (!requestedStudentId) {
      return jsonResponse(
        {
          success: false,
          error: "Bad Request: student_id is required.",
        },
        400,
      );
    }

    if (!paymentId) {
      return jsonResponse(
        {
          success: false,
          error: "Bad Request: payment_id is required.",
        },
        400,
      );
    }

    if (requestedStudentId.length > 100 || paymentId.length > 100) {
      return jsonResponse(
        {
          success: false,
          error: "Bad Request: Invalid ID length.",
        },
        400,
      );
    }

    // Prevent path traversal / invalid Cloudinary folder segments.
    const studentId = safePathSegment(requestedStudentId);
    const safePaymentId = safePathSegment(paymentId);

    if (!studentId || !safePaymentId) {
      return jsonResponse(
        {
          success: false,
          error: "Bad Request: Invalid student_id or payment_id.",
        },
        400,
      );
    }

    // ------------------------------------------------------------
    // 6. IDENTIFY WHETHER THE USER IS AN ADMIN
    // ------------------------------------------------------------
    const authEmail = normalize(user.email);
    const authPhone = normalize(user.phone);

    let isAdmin = false;

    // Check admin_users using actual existing columns.
    if (authEmail) {
      const { data: adminByEmail, error: adminEmailError } =
        await serviceClient
          .from("admin_users")
          .select("id, email, phone, role, status")
          .eq("email", user.email)
          .limit(1);

      if (adminEmailError) {
        console.error(
          "admin_users email lookup failed:",
          adminEmailError.message,
        );
      }

      if (adminByEmail && adminByEmail.length > 0) {
        const status = normalize(adminByEmail[0].status);

        if (!status || status === "active") {
          isAdmin = true;
        }
      }
    }

    if (!isAdmin && authPhone) {
      const { data: adminByPhone, error: adminPhoneError } =
        await serviceClient
          .from("admin_users")
          .select("id, email, phone, role, status")
          .eq("phone", user.phone)
          .limit(1);

      if (adminPhoneError) {
        console.error(
          "admin_users phone lookup failed:",
          adminPhoneError.message,
        );
      }

      if (adminByPhone && adminByPhone.length > 0) {
        const status = normalize(adminByPhone[0].status);

        if (!status || status === "active") {
          isAdmin = true;
        }
      }
    }

    // Also check the existing users table for an Admin role.
    if (!isAdmin && (authEmail || authPhone)) {
      let usersData: Array<{ id: string; role: string | null }> = [];

      if (authEmail) {
        const { data } = await serviceClient
          .from("users")
          .select("id, role")
          .eq("email", user.email)
          .limit(1);

        if (data) {
          usersData = data;
        }
      }

      if (usersData.length === 0 && authPhone) {
        const { data } = await serviceClient
          .from("users")
          .select("id, role")
          .eq("phone", user.phone)
          .limit(1);

        if (data) {
          usersData = data;
        }
      }

      if (usersData.length > 0) {
        const role = normalize(usersData[0].role);

        if (
          role === "admin" ||
          role === "super admin" ||
          role === "superadmin" ||
          role.includes("admin")
        ) {
          isAdmin = true;
        }
      }
    }

    // ------------------------------------------------------------
    // 7. AUTHORIZE THE STUDENT
    // ------------------------------------------------------------
    let isStudentAuthorized = false;

    /*
     * Admins are allowed to work with any student's payment.
     * Normal students must match the REAL students row.
     */
    if (!isAdmin) {
      const { data: studentRow, error: studentError } =
        await serviceClient
          .from("students")
          .select("id, email, phone")
          .eq("id", requestedStudentId)
          .maybeSingle();

      if (studentError) {
        console.error(
          "Student lookup failed:",
          studentError.message,
        );

        return jsonResponse(
          {
            success: false,
            error: "Unable to verify student authorization.",
          },
          500,
        );
      }

      if (!studentRow) {
        return jsonResponse(
          {
            success: false,
            error: "Student record not found.",
          },
          404,
        );
      }

      const studentEmail = normalize(studentRow.email);
      const studentPhone = normalize(studentRow.phone);

      const emailMatches =
        !!authEmail &&
        !!studentEmail &&
        authEmail === studentEmail;

      const phoneMatches =
        !!authPhone &&
        !!studentPhone &&
        authPhone === studentPhone;

      if (emailMatches || phoneMatches) {
        isStudentAuthorized = true;
      }
    }

    if (!isAdmin && !isStudentAuthorized) {
      return jsonResponse(
        {
          success: false,
          error:
            "Forbidden: This student record does not belong to the authenticated user.",
        },
        403,
      );
    }

    // ------------------------------------------------------------
    // 8. VERIFY PAYMENT BELONGS TO STUDENT
    // ------------------------------------------------------------
    /*
     * Your project has used different payment table names during
     * development. This checks the tables currently used by your
     * application without changing any table.
     *
     * It first checks `payments`, then `payment_verifications`,
     * then `payment_history`.
     */

    let paymentOwnerStudentId: string | null = null;
    let paymentFound = false;

    // A. payments
    {
      const { data, error } = await serviceClient
        .from("payments")
        .select("id, student_id")
        .eq("id", paymentId)
        .maybeSingle();

      if (!error && data) {
        paymentFound = true;
        paymentOwnerStudentId = String(data.student_id ?? "");
      }
    }

    // B. payment_verifications
    if (!paymentFound) {
      const { data, error } = await serviceClient
        .from("payment_verifications")
        .select("id, student_id")
        .eq("id", paymentId)
        .maybeSingle();

      if (!error && data) {
        paymentFound = true;
        paymentOwnerStudentId = String(data.student_id ?? "");
      }
    }

    // C. payment_history
    if (!paymentFound) {
      const { data, error } = await serviceClient
        .from("payment_history")
        .select("id, student_id")
        .eq("id", paymentId)
        .maybeSingle();

      if (!error && data) {
        paymentFound = true;
        paymentOwnerStudentId = String(data.student_id ?? "");
      }
    }

    if (!paymentFound) {
      return jsonResponse(
        {
          success: false,
          error: "Payment record not found.",
        },
        404,
      );
    }

    // Admin can upload for any valid payment.
    // Student can upload only for their own valid payment.
    if (!isAdmin) {
      if (
        normalize(paymentOwnerStudentId) !==
        normalize(requestedStudentId)
      ) {
        return jsonResponse(
          {
            success: false,
            error:
              "Forbidden: Payment does not belong to this student.",
          },
        );
      }
    }

    // ------------------------------------------------------------
    // 9. GENERATE UNIQUE CLOUDINARY PUBLIC ID
    // ------------------------------------------------------------
    const timestamp = Math.floor(Date.now() / 1000).toString();
    const randomId = crypto
      .randomUUID()
      .replace(/-/g, "")
      .slice(0, 16);

    const folder =
      `payment-screenshots/${studentId}/${safePaymentId}`;

    const publicId =
      `screenshot_${studentId}_${safePaymentId}_${timestamp}_${randomId}`;

    // ------------------------------------------------------------
    // 10. CLOUDINARY SIGNATURE
    // ------------------------------------------------------------
    /*
     * Cloudinary requires all signed upload parameters to be included
     * in the signature exactly as they will be sent to Cloudinary.
     */
    const paramsToSign: Record<string, string> = {
      folder,
      public_id: publicId,
      timestamp,
    };

    const sortedParamsString = Object.keys(paramsToSign)
      .sort()
      .map(
        (key) =>
          `${key}=${paramsToSign[key]}`,
      )
      .join("&");

    const stringToSign =
      `${sortedParamsString}${apiSecret}`;

    const signature = await generateSha1(stringToSign);

    // ------------------------------------------------------------
    // 11. RETURN ONLY CLIENT-SAFE VALUES
    // ------------------------------------------------------------
    return jsonResponse(
      {
        success: true,

        // Safe to send to Android:
        cloud_name: cloudName,
        api_key: apiKey,
        timestamp,
        signature,
        folder,
        public_id: publicId,

        upload_url:
          `https://api.cloudinary.com/v1_1/${cloudName}/image/upload`,
      },
      200,
    );
  } catch (error) {
    console.error(
      "cloudinary-sign unexpected error:",
      error instanceof Error
        ? error.message
        : String(error),
    );

    return jsonResponse(
      {
        success: false,
        error: "Internal server error.",
      },
      500,
    );
  }
});
