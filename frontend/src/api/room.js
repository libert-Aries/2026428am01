import request from '@/utils/request'

export function getRoomPage(params) {
  return request({
    url: '/room/page',
    method: 'get',
    params
  })
}

export function getRoomById(id) {
  return request({
    url: `/room/${id}`,
    method: 'get'
  })
}

export function addRoom(data) {
  return request({
    url: '/room',
    method: 'post',
    data
  })
}

export function updateRoom(data) {
  return request({
    url: '/room',
    method: 'put',
    data
  })
}

export function deleteRoom(id) {
  return request({
    url: `/room/${id}`,
    method: 'delete'
  })
}

export function getAvailableRooms() {
  return request({
    url: '/room/available',
    method: 'get'
  })
}
