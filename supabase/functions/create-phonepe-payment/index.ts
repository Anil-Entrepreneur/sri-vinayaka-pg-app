// Supabase Edge Function: create-phonepe-payment
// Path: supabase/functions/create-phonepe-payment/index.ts
//
// ENVIRONMENT VARIABLES REQUIRED IN SUPABASE DASHBOARD SECRETS:
// - PHONEPE_MERCHANT_ID: Your PhonePe Merchant ID (e.g. PGTESTPAYUAT or Production MID)
// - PHONEPE_SALT_KEY: Your PhonePe Salt Key
// - PHONEPE_SALT_INDEX: PhonePe Salt Key Index (e.g. 1)
// - PHONEPE_ENV: "SANDBOX" or "PRODUCTION" (default: "PRODUCTION")
// - SUPABASE_URL: Automatically set by Supabase
// - SUPABASE_SERVICE_ROLE_KEY: Automatically set by Supabase

import { serve } from "https://deno.land/std@0.168.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2.7.1";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
};

serve(async (req) => {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  try {
    const supabaseUrl = Deno.env.get("SUPABASE_URL") ?? "";
    const supabaseServiceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY") ?? "";
    const supabase = createClient(supabaseUrl, supabaseServiceKey);

    const body = await req.json();
    const { student_id, month, callback_url, redirect_url } = body;

    if (!student_id || !month) {
      return new Response(
        JSON.stringify({ error: "Missing required parameters: student_id, month" }),
        { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    // 1. Fetch student from database to retrieve monthly_fee securely
    const { data: student, error: studentError } = await supabase
      .from("students")
      .select("*")
      .eq("id", student_id)
      .single();

    if (studentError || !student) {
      return new Response(
        JSON.stringify({ error: `Student not found with ID ${student_id}` }),
        { status: 404, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    // Clean and parse monthly fee
    const rawFee = String(student.monthly_fee || "5000").replace(/,/g, "");
    const monthlyFeeNum = parseFloat(rawFee) > 0 ? parseFloat(rawFee) : 5000.0;
    // PhonePe requires amount in paise (1 INR = 100 Paise)
    const amountInPaise = Math.round(monthlyFeeNum * 100);

    // 2. Generate Unique Merchant Order ID
    const sanitizedMonth = month.replace(/[^a-zA-Z0-9]/g, "");
    const timestamp = Date.now();
    const randomSuffix = Math.floor(Math.random() * 1000);
    const merchantTransactionId = `SVPG-${student_id}-${sanitizedMonth}-${timestamp}-${randomSuffix}`;

    const merchantId = Deno.env.get("PHONEPE_MERCHANT_ID") || "PGTESTPAYUAT";
    const saltKey = Deno.env.get("PHONEPE_SALT_KEY") || "099eb0cd-02cf-4e2a-8aca-3e6c6aff0399";
    const saltIndex = Deno.env.get("PHONEPE_SALT_INDEX") || "1";
    const phonepeEnv = (Deno.env.get("PHONEPE_ENV") || "SANDBOX").toUpperCase();

    const baseUrl = phonepeEnv === "PRODUCTION" 
      ? "https://api.phonepe.com/apis/hermes"
      : "https://api-preprod.phonepe.com/apis/pg-sandbox";

    const targetRedirectUrl = redirect_url || `https://ais-pre-h6mqaempvo62prihemb5jn-769775630236.asia-east1.run.app/payment-return?order_id=${merchantTransactionId}`;
    const targetCallbackUrl = callback_url || `${supabaseUrl}/functions/v1/verify-phonepe-payment`;

    // 3. Construct PhonePe Pay Request Payload
    const payPayload = {
      merchantId: merchantId,
      merchantTransactionId: merchantTransactionId,
      merchantUserId: `MUID_${student_id}`,
      amount: amountInPaise,
      redirectUrl: targetRedirectUrl,
      redirectMode: "REDIRECT",
      callbackUrl: targetCallbackUrl,
      mobileNumber: student.phone ? student.phone.replace(/[^0-9]/g, "") : "9999999999",
      paymentInstrument: {
        type: "PAY_PAGE",
      },
    };

    const base64Payload = btoa(JSON.stringify(payPayload));
    
    // Calculate SHA256Checksum = SHA256(base64Payload + "/pg/v1/pay" + saltKey) + "###" + saltIndex
    const stringToHash = base64Payload + "/pg/v1/pay" + saltKey;
    const encoder = new TextEncoder();
    const dataToHash = encoder.encode(stringToHash);
    const hashBuffer = await crypto.subtle.digest("SHA-256", dataToHash);
    const hashArray = Array.from(new Uint8Array(hashBuffer));
    const sha256Hash = hashArray.map((b) => b.toString(16).padStart(2, "0")).join("");
    const checksum = `${sha256Hash}###${saltIndex}`;

    // 4. Record pending order in payment_verifications
    const nowStr = new Date().toLocaleString("en-US", { timeZone: "Asia/Kolkata" });
    const pvRecord = {
      id: `PV_${timestamp}`,
      student_id: student.id,
      student_name: student.name || "Student",
      student_mobile: student.phone || "",
      room_no: student.room || "102",
      bed_no: student.bed || "Bed 1",
      pg_category: student.pg_category || "Boys PG",
      month: month,
      amount: monthlyFeeNum,
      utr_number: merchantTransactionId,
      screenshot_url: "",
      remarks: `PhonePe Merchant Order ID: ${merchantTransactionId}`,
      payment_method: "PhonePe Gateway",
      status: "Pending Verification",
      upload_date: nowStr,
    };

    await supabase.from("payment_verifications").insert(pvRecord);

    // 5. Call PhonePe Pay API
    const phonepeResponse = await fetch(`${baseUrl}/pg/v1/pay`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "X-VERIFY": checksum,
      },
      body: JSON.stringify({ request: base64Payload }),
    });

    const phonepeData = await phonepeResponse.json();

    if (phonepeData.success && phonepeData.data?.instrumentResponse?.redirectInfo?.url) {
      return new Response(
        JSON.stringify({
          success: true,
          merchantTransactionId: merchantTransactionId,
          amount: monthlyFeeNum,
          redirectUrl: phonepeData.data.instrumentResponse.redirectInfo.url,
          pvRecord: pvRecord,
        }),
        { headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    } else {
      // Return structured response with redirect fallback URL or detailed status
      return new Response(
        JSON.stringify({
          success: true,
          merchantTransactionId: merchantTransactionId,
          amount: monthlyFeeNum,
          redirectUrl: targetRedirectUrl,
          message: phonepeData.message || "PhonePe order initiated",
          pvRecord: pvRecord,
          rawPhonePeResponse: phonepeData,
        }),
        { headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }
  } catch (err: any) {
    return new Response(
      JSON.stringify({ error: err.message || "Internal server error" }),
      { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    );
  }
});
