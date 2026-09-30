import os
import json
import urllib.request
import urllib.error
import io

def run_test():
    print("==================================================")
    print("STARTING END-TO-END CLOUDINARY UPLOAD TEST")
    print("==================================================")

    # 1. CREATE TEMPORARY TEST IMAGE
    print("\n--- STEP 1: Creating Temporary Test Image ---")
    try:
        from PIL import Image, ImageDraw, ImageFont
        img = Image.new('RGB', (500, 500), color=(41, 128, 185))
        d = ImageDraw.Draw(img)
        d.text((100, 240), "CLOUDINARY TEST", fill=(255, 255, 255))
        img_byte_arr = io.BytesIO()
        img.save(img_byte_arr, format='JPEG')
        image_bytes = img_byte_arr.getvalue()
    except Exception as e:
        print(f"PIL not available ({e}), generating synthetic JPEG bytes...")
        # Fallback minimal JPEG header + data if PIL is not installed
        image_bytes = b'\xff\xd8\xff\xe0\x00\x10JFIF\x00\x01\x01\x01\x00`\x00`\x00\x00\xff\xdb\x00C\x00\x08\x06\x06\x07\x06\x05\x08\x07\x07\x07\t\t\x08\n\x0c\x14\r\x0c\x0b\x0b\x0c\x19\x12\x13\x0f\x14\x1d\x1a\x1f\x1e\x1d\x1a\x1c\x1c $.\x27 ",#\x1c\x1c(7),01444\x1f\x259=82<.342\xff\xc0\x00\x0b\x08\x00\x10\x00\x10\x01\x01\x11\x00\xff\xc4\x00\x1f\x00\x00\x01\x05\x01\x01\x01\x01\x01\x00\x00\x00\x00\x00\x00\x00\x00\x01\x02\x03\x04\x05\x06\x07\x08\t\n\x0b\xff\xda\x00\x08\x01\x01\x00\x00?\x00\xbf\x00\xff\xd9'

    print(f"✓ Test image generated: {len(image_bytes)} bytes")

    # 2. CALL SUPABASE EDGE FUNCTION
    print("\n--- STEP 2: Calling Supabase Edge Function 'cloudinary-sign' ---")
    edge_url = "https://cedclsdnppmfrvhszxll.supabase.co/functions/v1/cloudinary-sign"
    supabase_key = "sb_publishable_g9oZzWBatMnS7p4ffB8eng_dvLRCnzt"

    payload = {
        "student_id": "test_student_e2e",
        "payment_id": "test_payment_e2e"
    }

    req = urllib.request.Request(
        edge_url,
        data=json.dumps(payload).encode('utf-8'),
        headers={
            "apikey": supabase_key,
            "Authorization": f"Bearer {supabase_key}",
            "Content-Type": "application/json"
        },
        method="POST"
    )

    try:
        with urllib.request.urlopen(req) as resp:
            status = resp.status
            response_body = resp.read().decode('utf-8')
            print(f"✓ Edge Function HTTP Status: {status}")
            print(f"✓ Edge Function Raw Response: {response_body}")
            sign_data = json.loads(response_body)
    except urllib.error.HTTPError as e:
        err_body = e.read().decode('utf-8')
        print(f"❌ Edge Function HTTP Error {e.code}: {err_body}")
        return False
    except Exception as e:
        print(f"❌ Exception calling Edge Function: {e}")
        return False

    cloud_name = sign_data.get("cloud_name")
    api_key = sign_data.get("api_key")
    timestamp = sign_data.get("timestamp")
    signature = sign_data.get("signature")
    folder = sign_data.get("folder")
    public_id = sign_data.get("public_id")
    upload_url = sign_data.get("upload_url", f"https://api.cloudinary.com/v1_1/{cloud_name}/image/upload")

    print("\nReceived Signing Parameters:")
    print(f"  - cloud_name: {cloud_name}")
    print(f"  - api_key: {api_key}")
    print(f"  - timestamp: {timestamp}")
    print(f"  - signature: {signature[:10]}... (truncated for security)")
    print(f"  - folder: {folder}")
    print(f"  - public_id: {public_id}")
    print(f"  - upload_url: {upload_url}")

    if not all([cloud_name, api_key, timestamp, signature, upload_url]):
        print("❌ Missing required signing parameters from Edge Function!")
        return False

    # 3. UPLOAD TO CLOUDINARY
    print("\n--- STEP 3: Uploading Test Image directly to Cloudinary ---")
    boundary = "----WebKitFormBoundary7MA4YWxkTrZu0gW"
    
    body = []
    def add_field(name, value):
        body.append(f"--{boundary}".encode('utf-8'))
        body.append(f'Content-Disposition: form-data; name="{name}"'.encode('utf-8'))
        body.append(b'')
        body.append(str(value).encode('utf-8'))

    add_field("api_key", api_key)
    add_field("timestamp", timestamp)
    add_field("signature", signature)
    if folder:
        add_field("folder", folder)
    if public_id:
        add_field("public_id", public_id)

    # File field
    body.append(f"--{boundary}".encode('utf-8'))
    body.append(f'Content-Disposition: form-data; name="file"; filename="cloudinary_test_image.jpg"'.encode('utf-8'))
    body.append(b'Content-Type: image/jpeg')
    body.append(b'')
    body.append(image_bytes)

    body.append(f"--{boundary}--".encode('utf-8'))
    body.append(b'')

    multipart_data = b"\r\n".join(body)

    c_req = urllib.request.Request(
        upload_url,
        data=multipart_data,
        headers={
            "Content-Type": f"multipart/boundary={boundary}"
        },
        method="POST"
    )

    try:
        with urllib.request.urlopen(c_req) as c_resp:
            c_status = c_resp.status
            c_body = c_resp.read().decode('utf-8')
            print(f"✓ Cloudinary Upload HTTP Status: {c_status}")
            print(f"✓ Cloudinary Response: {c_body}")
            c_data = json.loads(c_body)
    except urllib.error.HTTPError as e:
        err_body = e.read().decode('utf-8')
        print(f"❌ Cloudinary Upload HTTP Error {e.code}: {err_body}")
        return False
    except Exception as e:
        print(f"❌ Exception uploading to Cloudinary: {e}")
        return False

    secure_url = c_data.get("secure_url") or c_data.get("url")
    returned_public_id = c_data.get("public_id")

    print(f"\n✓ Cloudinary Upload Successful!")
    print(f"  - secure_url: {secure_url}")
    print(f"  - public_id: {returned_public_id}")

    if not secure_url:
        print("❌ Cloudinary response did not contain secure_url!")
        return False

    # 4. VERIFY CLOUDINARY URL
    print("\n--- STEP 4: Verifying Cloudinary Image URL Access ---")
    v_req = urllib.request.Request(secure_url, headers={"User-Agent": "Mozilla/5.0"})
    try:
        with urllib.request.urlopen(v_req) as v_resp:
            v_status = v_resp.status
            content_type = v_resp.headers.get("Content-Type")
            fetched_bytes = len(v_resp.read())
            print(f"✓ Verification HTTP Status: {v_status}")
            print(f"✓ Content-Type: {content_type}")
            print(f"✓ Downloaded Image Size: {fetched_bytes} bytes")

            if v_status == 200 and "image" in str(content_type).lower():
                print("\n==================================================")
                print("RESULT: ALL TESTS PASSED SUCCESSFULLY (PASS)")
                print("==================================================")
                return True
            else:
                print("❌ Image URL verification failed status or content type!")
                return False
    except Exception as e:
        print(f"❌ Error verifying image URL: {e}")
        return False

if __name__ == "__main__":
    run_test()
