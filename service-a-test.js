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

const client = new grpc.Client();
client.load(
  ['spring-boot-grpc-service-a/src/main/proto'],
  'user.proto'
);

export default () => {

  client.connect('localhost:4100', { plaintext: true });

  const rand = Math.floor(Math.random() * 100000000);

  // ───────── CREATE ─────────
  const createRes = client.invoke(
    'user.UserService/CreateUser',
    {
      user: {
        username: "user_" + rand,
        email: "user_" + rand + "@test.com",
        firstName: "Narayana",
        lastName: "Dev",
        phoneNumber: "9999999999",
        active: true,
        roles: ["USER"],
        address: {
          addressLine1: "Street 1",
          city: "Hyderabad",
          country: "India"
        }
      }
    }
  );

  check(createRes, {
    'Create OK': (r) => r && r.status === grpc.StatusOK,
  });

  const userId = createRes.message?.user?.id;

  // ───────── GET ─────────
  const getRes = client.invoke(
    'user.UserService/GetUser',
    { id: userId }
  );

  check(getRes, {
    'Get OK': (r) => r && r.status === grpc.StatusOK,
  });

  // ───────── UPDATE ─────────
  const updateRes = client.invoke(
    'user.UserService/UpdateUser',
    {
      id: userId,
      user: {
        firstName: "Updated",
        lastName: "User",
        email: "updated_" + rand + "@test.com",
        username: "updated_" + rand
      }
    }
  );

  check(updateRes, {
    'Update OK': (r) => r && r.status === grpc.StatusOK,
  });

  // ───────── GET AGAIN ─────────
  const getUpdated = client.invoke(
    'user.UserService/GetUser',
    { id: userId }
  );

  check(getUpdated, {
    'Get After Update OK': (r) => r && r.status === grpc.StatusOK,
  });

  // ───────── DELETE ─────────
  const deleteRes = client.invoke(
    'user.UserService/DeleteUser',
    { id: userId }
  );

  check(deleteRes, {
    'Delete OK': (r) => r && r.status === grpc.StatusOK,
  });

  // ───────── CONFIRM DELETE ─────────
  const getAfterDelete = client.invoke(
    'user.UserService/GetUser',
    { id: userId }
  );

  check(getAfterDelete, {
    'Get After Delete NOT_FOUND': (r) =>
      r && r.status === grpc.StatusNotFound,
  });

  client.close();
  sleep(0.05);
};