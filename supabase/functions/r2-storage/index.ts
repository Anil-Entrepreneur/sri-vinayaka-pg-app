// Supabase Edge Function: r2-storage
// Path: supabase/functions/r2-storage/index.ts
//
// ENVIRONMENT VARIABLES REQUIRED IN SUPABASE DASHBOARD SECRETS:
// - R2_ACCOUNT_ID: Cloudflare Account ID
// - R2_ACCESS_KEY_ID: Cloudflare R2 Access Key ID
// - R2_SECRET_ACCESS_KEY: Cloudflare R2 Secret Access Key
// - R2_BUCKET_NAME: Cloudflare R2 Bucket Name (e.g. payment-screenshots)

import { serve } from "https://deno.land/std@0.168.0/http/server.ts";
import { S3Client, PutObjectCommand, GetObjectCommand } from "https://esm.sh/@aws-sdk/client-s3@3.525.0";
import { getSignedUrl } from "https://esm.sh/@aws-sdk/s3-request-presigner@3.525.0";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
};

serve(async (req) => {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  try {
    const accountId = Deno.env.get("R2_ACCOUNT_ID") ?? "";
    const accessKeyId = Deno.env.get("R2_ACCESS_KEY_ID") ?? "";
    const secretAccessKey = Deno.env.get("R2_SECRET_ACCESS_KEY") ?? "";
    const bucketName = Deno.env.get("R2_BUCKET_NAME") ?? "payment-screenshots";

    if (!accountId || !accessKeyId || !secretAccessKey) {
      return new Response(
        JSON.stringify({
          error: "Cloudflare R2 credentials (R2_ACCOUNT_ID, R2_ACCESS_KEY_ID, R2_SECRET_ACCESS_KEY) are not configured in Supabase secrets."
        }),
        { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    const s3Client = new S3Client({
      region: "auto",
      endpoint: `https://${accountId}.r2.cloudflarestorage.com`,
      credentials: {
        accessKeyId,
        secretAccessKey,
      },
    });

    const body = await req.json();
    const { action, student_id, payment_id, filename, content_type, image_path } = body;

    if (action === "get-upload-url") {
      if (!student_id || !filename) {
        return new Response(
          JSON.stringify({ error: "Missing required parameters: student_id, filename" }),
          { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } }
        );
      }

      const sanitizedStudentId = student_id.replace(/[^a-zA-Z0-9_-]/g, "");
      const sanitizedPaymentId = (payment_id || "payment").replace(/[^a-zA-Z0-9_-]/g, "");
      const timestamp = Date.now();
      const sanitizedFilename = filename.replace(/[^a-zA-Z0-9._-]/g, "_");
      
      const objectKey = `payment-screenshots/${sanitizedStudentId}/${sanitizedPaymentId}/${timestamp}_${sanitizedFilename}`;

      const command = new PutObjectCommand({
        Bucket: bucketName,
        Key: objectKey,
        ContentType: content_type || "image/jpeg",
      });

      const uploadUrl = await getSignedUrl(s3Client, command, { expiresIn: 3600 });

      return new Response(
        JSON.stringify({
          success: true,
          upload_url: uploadUrl,
          image_path: objectKey,
        }),
        { headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    if (action === "get-view-url") {
      if (!image_path) {
        return new Response(
          JSON.stringify({ error: "Missing required parameter: image_path" }),
          { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } }
        );
      }

      const command = new GetObjectCommand({
        Bucket: bucketName,
        Key: image_path,
      });

      const viewUrl = await getSignedUrl(s3Client, command, { expiresIn: 3600 });

      return new Response(
        JSON.stringify({
          success: true,
          view_url: viewUrl,
        }),
        { headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    return new Response(
      JSON.stringify({ error: "Invalid action. Use 'get-upload-url' or 'get-view-url'." }),
      { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    );
  } catch (err: any) {
    return new Response(
      JSON.stringify({ error: err.message || "Internal server error" }),
      { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    );
  }
});
