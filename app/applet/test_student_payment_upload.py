import json
import urllib.request
import urllib.error
import io

def test_full_payment_flow():
    print("==================================================")
    print("TESTING LIVE PAYMENT SCREENSHOT UPLOAD & VERIFICATION")
    print("==================================================")

    # 1. READ OR CREATE VALID REAL IMAGE BYTES (Valid JPEG header & frame)
    print("\n[STEP 1] Preparing Valid Image Bytes...")
    image_bytes = bytes.fromhex(
        "ffd8ffe000104a46494600010101006000600000ffdb004300080606070605080707070909080a0c140d0c0b0b0c1912130f141d1a1f1e1d1a1c1c20242e272022231c1c28372930313434341f25393d38323c2e333432ffdb0043010909090c0b0c180d0d1832211c213232323232323232323232323232323232323232323232323232323232323232323232323232323232323232323232323232ffc00011080010001003012200021101031101ffc4001f00000105010101010100000000000000000102030405060708090a0bffc400b5100002010303020403050504040000017d0102030004110512213141132251610614328191a1082342b1c11552d1f02433627282090a161718191a25262728292a3435363738393a434445464748494a535455565758595a636465666768696a737475767778797a838485868788898a92939495969798999aa2a3a4a5a6a7a8a9aab2b3b4b5b6b7b8b9bac2c3c4c5c6c7c8c9cad2d3d4d5d6d7d8d9dae1e2e3e4e5e6e7e8e9eaf1f2f3f4f5f6f7f8f9fa0102030405060708090a0bffc4001f01000301010101010100000000000000000102030405060708090a0bffc400b51100020102040403040705040400010277000102031104052131061241516107227113328191e1082342b1c1d1f0142452627282090a15161718191a25262728292a333435363738393a434445464748494a535455565758595a636465666768696a737475767778797a838485868788898aa2a3a4a5a6a7a8a9aab2b3b4b5b6b7b8b9bac2c3c4c5c6c7c8c9cad2d3d4d5d6d7d8d9dae1e2e3e4e5e6e7e8e9eaf1f2f3f4f5f6f7f8f9fa00ffda000c03010002110311003f00f5fc0bf9e3fd53fdffd9"
    )
    print(f"✓ Valid JPEG image bytes prepared: {len(image_bytes)} bytes")

    student_id = "S100"
    payment_id = "August_2026"
    supabase_key = "sb_publishable_g9oZzWBatMnS7p4ffB8eng_dvLRCnzt"

    # 2. UPLOAD TO CLOUDINARY
    print("\n[STEP 2] Uploading Image Bytes Directly to Cloudinary...")
    cloud_name = "rtqmntby"
    upload_preset = "cloudinary-sign"
    upload_url = f"https://api.cloudinary.com/v1_1/{cloud_name}/image/upload"
    boundary = "----WebKitFormBoundary7MA4YWxkTrZu0gW"

    body = []
    def add_field(name, value):
        body.append(f"--{boundary}".encode('utf-8'))
        body.append(f'Content-Disposition: form-data; name="{name}"'.encode('utf-8'))
        body.append(b'')
        body.append(str(value).encode('utf-8'))

    add_field("upload_preset", upload_preset)
    add_field("folder", f"payment-screenshots/{student_id}/{payment_id}")

    body.append(f"--{boundary}".encode('utf-8'))
    body.append(f'Content-Disposition: form-data; name="file"; filename="screenshot_5000.jpg"'.encode('utf-8'))
    body.append(b'Content-Type: image/jpeg')
    body.append(b'')
    body.append(image_bytes)
    body.append(f"--{boundary}--".encode('utf-8'))
    body.append(b'')

    multipart_data = b"\r\n".join(body)

    c_req = urllib.request.Request(
        upload_url,
        data=multipart_data,
        headers={"Content-Type": f"multipart/form-data; boundary={boundary}"},
        method="POST"
    )

    try:
        with urllib.request.urlopen(c_req) as c_resp:
            c_data = json.loads(c_resp.read().decode('utf-8'))
            secure_url = c_data.get("secure_url")
            c_bytes = c_data.get("bytes", 0)
            c_width = c_data.get("width", 0)
            c_height = c_data.get("height", 0)

            print(f"✓ Cloudinary Upload Succeeded!")
            print(f"  - Secure URL: {secure_url}")
            print(f"  - Public ID: {c_data.get('public_id')}")
            print(f"  - Stored Bytes: {c_bytes}")
            print(f"  - Dimensions: {c_width}x{c_height}")

            assert c_bytes > 0, "Cloudinary stored zero bytes!"
            assert c_width > 0 and c_height > 0, "Cloudinary stored invalid dimensions!"
            assert secure_url and secure_url.startswith("https://"), "Secure URL invalid!"

    except Exception as e:
        print(f"❌ Cloudinary upload failed: {e}")
        return False

    # 3. SAVE TO SUPABASE DB IN payment_verifications TABLE
    print("\n[STEP 3] Saving Cloudinary URL to Supabase 'payment_verifications' table...")
    db_url = "https://cedclsdnppmfrvhszxll.supabase.co/rest/v1/payment_verifications"
    
    db_payload = {
        "student_id": student_id,
        "payment_month": payment_id,
        "screenshot_url": secure_url,
        "amount": 5000.0,
        "status": "Pending Verification"
    }

    db_req = urllib.request.Request(
        db_url,
        data=json.dumps(db_payload).encode('utf-8'),
        headers={
            "apikey": supabase_key,
            "Authorization": f"Bearer {supabase_key}",
            "Content-Type": "application/json",
            "Prefer": "resolution=merge-duplicates"
        },
        method="POST"
    )

    try:
        with urllib.request.urlopen(db_req) as db_resp:
            print(f"✓ Database save response HTTP status: {db_resp.status}")
    except Exception as e:
        print(f"❌ Database save failed: {e}")
        return False

    # 4. FETCH RECORD BACK FROM SUPABASE TO VERIFY 'See Proof' FUNCTION
    print("\n[STEP 4] Fetching record back from Supabase to verify 'See Proof' data...")
    query_url = f"{db_url}?student_id=eq.{student_id}&payment_month=eq.{payment_id}&select=*"
    q_req = urllib.request.Request(
        query_url,
        headers={
            "apikey": supabase_key,
            "Authorization": f"Bearer {supabase_key}"
        },
        method="GET"
    )

    try:
        with urllib.request.urlopen(q_req) as q_resp:
            records = json.loads(q_resp.read().decode('utf-8'))
            print(f"✓ Fetched {len(records)} record(s) from Supabase:")
            for rec in records:
                print(f"  - Student: {rec.get('student_id')}")
                print(f"  - Month: {rec.get('payment_month')}")
                print(f"  - Screenshot URL: {rec.get('screenshot_url')}")
                print(f"  - Status: {rec.get('status')}")
                assert rec.get('screenshot_url') == secure_url, "Saved screenshot URL does not match Cloudinary secure URL!"
    except Exception as e:
        print(f"❌ Failed to fetch database record: {e}")
        return False

    print("\n==================================================")
    print("ALL VERIFICATION CHECKS PASSED PERFECTLY (SUCCESS)")
    print("==================================================")
    return True

if __name__ == "__main__":
    test_full_payment_flow()
