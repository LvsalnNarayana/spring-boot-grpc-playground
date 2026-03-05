import grpc from 'k6/net/grpc';
import { check, sleep } from 'k6';

export const options = {
  scenarios: {
    grpc_load: {
      executor: 'constant-vus',
      vus: 50,
      duration: '30s',
    },
  },
};

// Each VU gets its own instance of this file scope
const client = new grpc.Client();
client.load(
  ['spring-boot-grpc-service-b/src/main/proto'],
  'record.proto'
);

let connected = false;

export default function () {

  // Connect once per VU
  if (!connected) {
    client.connect('localhost:4300', { plaintext: true });
    connected = true;
  }

  const rand = Math.floor(Math.random() * 100000000);
  const userId = "11111111-1111-1111-1111-111111111111";

  // ───────── CREATE ─────────
  const createRes = client.invoke(
    'record.RecordService/CreateRecord',
    {
      title: "Post " + rand,
      description: "Description " + rand,
      userId: userId
    }
  );

  check(createRes, {
    'Create OK': (r) => r && r.status === grpc.StatusOK,
  });

  const recordId = createRes.message?.record?.id;

  if (!recordId) {
    sleep(0.05);
    return;
  }

  // ───────── GET ─────────
  const getRes = client.invoke(
    'record.RecordService/GetRecord',
    { id: recordId }
  );

  check(getRes, {
    'Get OK': (r) => r && r.status === grpc.StatusOK,
  });

  // ───────── UPDATE ─────────
  const updateRes = client.invoke(
    'record.RecordService/UpdateRecord',
    {
      id: recordId,
      title: "Updated " + rand,
      description: "Updated Desc " + rand
    }
  );

  check(updateRes, {
    'Update OK': (r) => r && r.status === grpc.StatusOK,
  });

  // ───────── GET AFTER UPDATE ─────────
  const getUpdated = client.invoke(
    'record.RecordService/GetRecord',
    { id: recordId }
  );

  check(getUpdated, {
    'Get After Update OK': (r) => r && r.status === grpc.StatusOK,
  });

  // ───────── LIKE ─────────
  const likeRes = client.invoke(
    'record.RecordService/LikeRecord',
    {
      recordId: recordId,
      userId: userId
    }
  );

  check(likeRes, {
    'Like OK': (r) => r && r.status === grpc.StatusOK,
  });

  // ───────── DELETE ─────────
  const deleteRes = client.invoke(
    'record.RecordService/DeleteRecord',
    { id: recordId }
  );

  check(deleteRes, {
    'Delete OK': (r) => r && r.status === grpc.StatusOK,
  });

  // ───────── CONFIRM DELETE ─────────
  const getAfterDelete = client.invoke(
    'record.RecordService/GetRecord',
    { id: recordId }
  );

  check(getAfterDelete, {
    'Get After Delete NOT_FOUND': (r) =>
      r && r.status === grpc.StatusNotFound,
  });

  sleep(0.05);
}