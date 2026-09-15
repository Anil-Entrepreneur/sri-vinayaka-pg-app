// Supabase Edge Function: verify-phonepe-payment
// Path: supabase/functions/verify-phonepe-payment/index.ts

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

    let merchantTransactionId = "";

    if (req.method === "GET") {
      const url = new URL(req.url);
      merchantTransactionId = url.searchParams.get("merchantTransactionId") || url.searchParams.get("order_id") || "";
    } else {
      const body = await req.json();
      merchantTransactionId = body.merchantTransactionId || body.order_id || body.response?.data?.merchantTransactionId || "";
    }

    if (!merchantTransactionId) {
      return new Response(
        JSON.stringify({ error: "Missing merchantTransactionId" }),
        { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    const merchantId = Deno.env.get("PHONEPE_MERCHANT_ID") || "PGTESTPAYUAT";
    const saltKey = Deno.env.get("PHONEPE_SALT_KEY") || "099eb0cd-02cf-4e2a-8aca-3e6c6aff0399";
    const saltIndex = Deno.env.get("PHONEPE_SALT_INDEX") || "1";
    const phonepeEnv = (Deno.env.get("PHONEPE_ENV") || "SANDBOX").toUpperCase();

    const baseUrl = phonepeEnv === "PRODUCTION" 
      ? "https://api.phonepe.com/apis/hermes"
      : "https://api-preprod.phonepe.com/apis/pg-sandbox";

    // Calculate SHA256Checksum = SHA256("/pg/v1/status/" + merchantId + "/" + merchantTransactionId + saltKey) + "###" + saltIndex
    const stringToHash = `/pg/v1/status/${merchantId}/${merchantTransactionId}${saltKey}`;
    const encoder = new TextEncoder();
    const dataToHash = encoder.encode(stringToHash);
    const hashBuffer = await crypto.subtle.digest("SHA-256", dataToHash);
    const hashArray = Array.from(new Uint8Array(hashBuffer));
    const sha256Hash = hashArray.map((b) => b.toString(16).padStart(2, "0")).join("");
    const checksum = `${sha256Hash}###${saltIndex}`;

    // Call PhonePe Status API
    const statusResponse = await fetch(`${baseUrl}/pg/v1/status/${merchantId}/${merchantTransactionId}`, {
      method: "GET",
      headers: {
        "Content-Type": "application/json",
        "X-VERIFY": checksum,
        "X-MERCHANT-ID": merchantId,
      },
    });

    const statusData = await statusResponse.json();
    const isSuccess = statusData.code === "PAYMENT_SUCCESS" || statusData.success === true;
    const phonepeTransactionId = statusData.data?.transactionId || `PP_${Date.now()}`;

    // Query existing verification record
    const { data: pvRecords } = await supabase
      .from("payment_verifications")
      .select("*")
      .eq("utr_number", merchantTransactionId);

    const pvRecord = pvRecords && pvRecords.length > 0 ? pvRecords[0] : null;

    if (isSuccess) {
      const receiptNo = `SVPGR-2026-${Math.floor(100000 + Math.random() * 900000)}`;
      const nowStr = new Date().toLocaleString("en-US", { timeZone: "Asia/Kolkata" });

      // Update payment_verifications to Approved
      if (pvRecord) {
        await supabase
          .from("payment_verifications")
          .update({
            status: "Approved",
            approved_by: "PhonePe Gateway",
            approval_date: nowStr,
            receipt_no: receiptNo,
            remarks: `PhonePe Txn ID: ${phonepeTransactionId} | Merchant Order: ${merchantTransactionId}`,
          })
          .eq("id", pvRecord.id);
      }

      // Record in Income table
      const studentName = pvRecord?.student_name || "Student";
      const studentId = pvRecord?.student_id || "S100";
      const month = pvRecord?.month || "August 2026";
      const amount = pvRecord?.amount || 5000.0;

      await supabase.from("income").insert({
        id: `INC_${Date.now()}`,
        category: "Hostel Fee",
        amount: amount,
        date: nowStr,
        month: month,
        student_name: studentName,
        student_id: studentId,
        payment_method: "PhonePe Gateway",
        remarks: `PhonePe Txn ID: ${phonepeTransactionId} (Order: ${merchantTransactionId})`,
      });

      // Insert Notification
      await supabase.from("notifications").insert({
        id: `NOTIF_${Date.now()}`,
        category: "Payment Verification",
        title: "PhonePe Payment Verified 🎉",
        message: `Your payment of ₹${amount} for ${month} has been successfully verified via PhonePe Gateway.`,
        date_time: nowStr,
        is_read: false,
      });

      return new Response(
        JSON.stringify({
          success: true,
          status: "Paid",
          code: statusData.code,
          phonepeTransactionId: phonepeTransactionId,
          merchantTransactionId: merchantTransactionId,
          receiptNo: receiptNo,
        }),
        { headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    } else {
      const isFailed = statusData.code === "PAYMENT_ERROR" || statusData.code === "PAYMENT_DECLINED";
      const isCancelled = statusData.code === "PAYMENT_CANCELLED" || statusData.code === "USER_CANCEL";
      const finalStatus = isFailed ? "Payment Failed" : isCancelled ? "Payment Cancelled" : "Pending Verification";

      if (pvRecord) {
        await supabase
          .from("payment_verifications")
          .update({
            status: finalStatus,
            remarks: `PhonePe Response: ${statusData.message || statusData.code}`,
          })
          .eq("id", pvRecord.id);
      }

      return new Response(
        JSON.stringify({
          success: false,
          status: finalStatus,
          code: statusData.code,
          message: statusData.message || "Payment not completed",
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
