import http from "k6/http";
import { check, sleep } from "k6";

export const options = {
  scenarios: {
    rest_load: {
      executor: "constant-vus",
      vus: 50,
      duration: "30s",
    },
  },
};

const USER_URL = "http://localhost:5000/user";
const RECORD_URL = "http://localhost:5000/record";

export default function () {

  const rand = Math.floor(Math.random() * 1000000);

  const params = {
    headers: {
      "Content-Type": "application/json",
    },
  };

  // ───────── CREATE USER ─────────
  const createUserPayload = JSON.stringify({
    username: "user_" + rand,
    email: "user_" + rand + "@test.com",
    firstName: "Narayana",
    lastName: "Dev",
    phoneNumber: "9999999999",
    roles: ["USER"],
    address: {
      addressLine1: "Street 1",
      addressLine2: "Street 2",
      city: "Hyderabad",
      state: "Telangana",
      country: "India",
      zipCode: "500001"
    }
  });

  const createUserRes = http.post(USER_URL, createUserPayload, params);

  check(createUserRes, {
    "Create User OK": (r) => r.status === 200 || r.status === 201,
  });

  let userId;

  try {
    userId = createUserRes.json()?.id;
  } catch (e) {
    sleep(0.1);
    return;
  }

  if (!userId) {
    sleep(0.1);
    return;
  }

  // ───────── CREATE RECORD ─────────
  const createRecordPayload = JSON.stringify({
    userId: userId,
    title: "Record " + rand,
    description: "Load test record"
  });

  const createRecordRes = http.post(RECORD_URL, createRecordPayload, params);

  check(createRecordRes, {
    "Create Record OK": (r) => r.status === 200 || r.status === 201,
  });

  let recordId;

  try {
    recordId = createRecordRes.json()?.id;
  } catch (e) {
    sleep(0.1);
    return;
  }

  if (!recordId) {
    sleep(0.1);
    return;
  }

  // ───────── GET RECORD ─────────
  const getRecordRes = http.get(`${RECORD_URL}/${recordId}`);

  check(getRecordRes, {
    "Get Record OK": (r) => r.status === 200,
  });

  // ───────── LIKE RECORD ─────────
  const likeRes = http.post(
    `${RECORD_URL}/${recordId}/like?userId=${userId}`,
    null,
    params
  );

  check(likeRes, {
    "Like Record OK": (r) => r.status === 200,
  });

  // ───────── UNLIKE RECORD ─────────
  const unlikeRes = http.post(
    `${RECORD_URL}/${recordId}/unlike?userId=${userId}`,
    null,
    params
  );

  check(unlikeRes, {
    "Unlike Record OK": (r) => r.status === 200,
  });

  // ───────── GET RECORDS BY USER ─────────
  const listRecordsRes = http.get(`${RECORD_URL}?userId=${userId}`);

  check(listRecordsRes, {
    "List Records OK": (r) => r.status === 200,
  });

  // ───────── UPDATE RECORD ─────────
  const updateRecordPayload = JSON.stringify({
    title: "Updated Record " + rand,
    description: "Updated by k6"
  });

  const updateRecordRes = http.put(
    `${RECORD_URL}/${recordId}`,
    updateRecordPayload,
    params
  );

  check(updateRecordRes, {
    "Update Record OK": (r) => r.status === 200,
  });

  // ───────── DELETE RECORD ─────────
  const deleteRecordRes = http.del(`${RECORD_URL}/${recordId}`);

  check(deleteRecordRes, {
    "Delete Record OK": (r) =>
      typeof r.body === "string" && r.status === 200,
  });

  // ───────── DELETE USER ─────────
  const deleteUserRes = http.del(`${USER_URL}/${userId}`);

  check(deleteUserRes, {
    "Delete User OK": (r) =>
      typeof r.body === "string" && r.status === 200,
  });

  sleep(0.05);
}