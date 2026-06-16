import request from "@/utils/request";

export function listRider(query) {
  return request({
    url: "/campus/rider/list",
    method: "get",
    params: query,
  });
}

export function getRider(riderId) {
  return request({
    url: "/campus/rider/" + riderId,
    method: "get",
  });
}

export function addRider(data) {
  return request({
    url: "/campus/rider",
    method: "post",
    data: data,
  });
}

export function updateRider(data) {
  return request({
    url: "/campus/rider",
    method: "put",
    data: data,
  });
}

export function deleteRider(riderIds) {
  return request({
    url: "/campus/rider/" + riderIds,
    method: "delete",
  });
}

export function changeRiderStatus(riderId, status) {
  return request({
    url: "/campus/rider/changeStatus",
    method: "put",
    data: { riderId: riderId, status: status },
  });
}

export function listRiderTasks(riderId, query) {
  return request({
    url: "/campus/rider/" + riderId + "/tasks",
    method: "get",
    params: query,
  });
}
