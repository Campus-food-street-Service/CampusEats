import request from "@/utils/request";

export function listCampus(query) {
  return request({
    url: "/campus/campus/list",
    method: "get",
    params: query,
  });
}

export function getCampus(campusId) {
  return request({
    url: "/campus/campus/" + campusId,
    method: "get",
  });
}

export function addCampus(data) {
  return request({
    url: "/campus/campus",
    method: "post",
    data: data,
  });
}

export function updateCampus(data) {
  return request({
    url: "/campus/campus",
    method: "put",
    data: data,
  });
}

export function deleteCampus(campusIds) {
  return request({
    url: "/campus/campus/" + campusIds,
    method: "delete",
  });
}

export function listBuilding(query) {
  return request({
    url: "/campus/building/list",
    method: "get",
    params: query,
  });
}

export function getBuilding(buildingId) {
  return request({
    url: "/campus/building/" + buildingId,
    method: "get",
  });
}

export function addBuilding(data) {
  return request({
    url: "/campus/building",
    method: "post",
    data: data,
  });
}

export function updateBuilding(data) {
  return request({
    url: "/campus/building",
    method: "put",
    data: data,
  });
}

export function deleteBuilding(buildingIds) {
  return request({
    url: "/campus/building/" + buildingIds,
    method: "delete",
  });
}
