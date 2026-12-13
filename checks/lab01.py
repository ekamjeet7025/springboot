"""Run against a disposable DevConnect database with a Java skill. See README."""
import json
import os
from urllib.error import HTTPError
from urllib.request import Request, urlopen
from uuid import uuid4

base = os.getenv("API_URL", "http://localhost:8080") + "/api/v1"
skill_id = int(os.environ["JAVA_SKILL_ID"])
token = uuid4().hex[:10]


def call(method, path, body=None, expected=200):
    data = json.dumps(body).encode() if body is not None else None
    request = Request(base + path, data, {"Content-Type": "application/json"}, method=method)
    try:
        response = urlopen(request, timeout=10)
    except HTTPError as error:
        response = error
    with response:
        raw = response.read()
        assert response.status == expected, (method, path, response.status, raw)
        print(method, path, response.status)
        return json.loads(raw) if raw and expected < 400 else None


developers = "/developers"
projects = "/projects"
profile = dict(name="Sam", email=token + "@example.org", phoneNumber=str(int(token, 16)),
               bio="Student", city="Bengaluru", yearsOfExperience=1, skillIds=[skill_id])
owner = call("POST", developers, profile, 201)
owner_id = owner["developerId"]
dev = f"{developers}/{owner_id}"
assert set(owner) == set(profile) | {"developerId", "createdAt", "updatedAt", "gitHubUrl", "linkedInUrl"}
assert call("GET", dev)["email"] == profile["email"]
assert any(d["developerId"] == owner_id for d in call("GET", developers))
call("POST", developers, profile, 409)
member = call("POST", developers, dict(profile, name="Lee", email="lee" + profile["email"],
                                       phoneNumber="9" + profile["phoneNumber"]), 201)
member_id = member["developerId"]
call("PATCH", dev, {"email": member["email"]}, 409)
call("PATCH", dev, {"skillIds": [-1]}, 404)
call("PUT", dev, {"name": "Incomplete"}, 400)
updated = call("PUT", dev, dict(profile, city="Delhi", skillIds=[]))
assert updated["city"] == "Delhi" and updated["skillIds"] == []
patched = call("PATCH", dev, {"bio": "Updated", "city": None})
assert patched["bio"] == "Updated" and patched["city"] == "Delhi"
assert patched["developerId"] == owner_id and patched["createdAt"] == updated["createdAt"]
assert any(d["developerId"] == member_id for d in call("GET", developers + "/search?skill=jAvA"))
assert call("GET", developers + "/search?skill=missing" + token) == []
project = dict(title="Lab " + token, description="API", status="OPEN",
               ownerId=owner_id, memberIds=[member_id])
created = call("POST", projects, project, 201)
pid = created["projectId"]
path = f"{projects}/{pid}"
assert set(created) == set(project) | {"projectId", "createdAt", "updatedAt"}
assert call("GET", path)["memberIds"] == [member_id]
assert any(p["projectId"] == pid for p in call("GET", projects))
for developer_id in (owner_id, member_id):
    matches = call("GET", projects + "/developer/" + str(developer_id))
    assert sum(p["projectId"] == pid for p in matches) == 1
assert any(p["projectId"] == pid for p in call("GET", projects + "/search?skill=java"))
assert call("GET", projects + "/search?skill=missing" + token) == []
call("POST", projects, dict(project, ownerId=-1), 404)
call("PATCH", path, {"memberIds": [owner_id]}, 409)
call("PATCH", path, {"memberIds": [member_id, member_id]}, 409)
call("PATCH", path, {"memberIds": [-1]}, 404)
assert call("GET", path)["memberIds"] == [member_id]
replacement = call("PUT", path, dict(project, description="Replaced", memberIds=[]))
assert replacement["memberIds"] == [] and replacement["description"] == "Replaced"
assert call("GET", projects + "/developer/" + str(member_id)) == []
edited = call("PATCH", path, {"status": "COMPLETED", "memberIds": [member_id], "title": None})
assert edited["status"] == "COMPLETED" and edited["title"] == project["title"]
assert edited["description"] == "Replaced" and edited["memberIds"] == [member_id]
assert edited["createdAt"] == replacement["createdAt"]
for missing in ("/developers/-1", "/projects/-1", "/projects/developer/-1"):
    call("GET", missing, expected=404)
print("After restart, GET", dev, "and", path, "and verify Updated and COMPLETED.")
