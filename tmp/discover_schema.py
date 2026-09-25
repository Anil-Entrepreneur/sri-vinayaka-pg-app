import urllib.request
import json

url = "https://cedclsdnppmfrvhszxll.supabase.co/rest/v1"
key = "sb_publishable_g9oZzWBatMnS7p4ffB8eng_dvLRCnzt"

headers = {
    "apikey": key,
    "Authorization": f"Bearer {key}",
    "Content-Type": "application/json",
    "Prefer": "return=representation"
}

def test_post(table, payload):
    req = urllib.request.Request(f"{url}/{table}", data=json.dumps(payload).encode(), headers=headers, method="POST")
    try:
        with urllib.request.urlopen(req) as resp:
            data = json.loads(resp.read().decode())
            return True, resp.status, data
    except urllib.error.HTTPError as e:
        return False, e.code, e.read().decode()

print("--- DISCOVERING PAYMENT_VERIFICATIONS REQUIRED COLUMNS ---")
p_pv = {}
for i in range(20):
    ok, status, resp = test_post("payment_verifications", p_pv)
    if ok:
        print(f"SUCCESS! Created record: {resp}")
        record_id = resp[0]["id"] if isinstance(resp, list) else resp.get("id")
        if record_id:
            del_req = urllib.request.Request(f"{url}/payment_verifications?id=eq.{record_id}", headers=headers, method="DELETE")
            try: urllib.request.urlopen(del_req)
            except: pass
        break
    else:
        print(f"Step {i}: {resp}")
        err_obj = json.loads(resp)
        msg = err_obj.get("message", "")
        if "null value in column" in msg:
            col = msg.split('"')[1]
            if col == "amount":
                p_pv[col] = 5000.0
            elif col == "created_at" or col == "upload_date" or col == "submitted_date" or col == "payment_date" or col == "approval_date":
                p_pv[col] = "2026-09-23T00:00:00Z"
            else:
                p_pv[col] = f"test_{col}"
        elif "Could not find the" in msg:
            col = msg.split("'")[1]
            if col in p_pv: del p_pv[col]
        else:
            print(f"Other error: {resp}")
            break

print("\n--- FINAL REQUIRED PAYLOAD FOR payment_verifications ---")
print(json.dumps(p_pv, indent=2))

print("\n--- DISCOVERING PAYMENT_HISTORY REQUIRED COLUMNS ---")
p_ph = {}
for i in range(20):
    ok, status, resp = test_post("payment_history", p_ph)
    if ok:
        print(f"SUCCESS! Created record: {resp}")
        record_id = resp[0]["id"] if isinstance(resp, list) else resp.get("id")
        if record_id:
            del_req = urllib.request.Request(f"{url}/payment_history?id=eq.{record_id}", headers=headers, method="DELETE")
            try: urllib.request.urlopen(del_req)
            except: pass
        break
    else:
        print(f"Step {i}: {resp}")
        err_obj = json.loads(resp)
        msg = err_obj.get("message", "")
        if "null value in column" in msg:
            col = msg.split('"')[1]
            if col == "amount":
                p_ph[col] = 5000.0
            elif col == "created_at" or col == "upload_date" or col == "submitted_date" or col == "payment_date" or col == "approval_date":
                p_ph[col] = "2026-09-23T00:00:00Z"
            else:
                p_ph[col] = f"test_{col}"
        elif "Could not find the" in msg:
            col = msg.split("'")[1]
            if col in p_ph: del p_ph[col]
        else:
            print(f"Other error: {resp}")
            break

print("\n--- FINAL REQUIRED PAYLOAD FOR payment_history ---")
print(json.dumps(p_ph, indent=2))
