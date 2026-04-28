import request from '@/utils/request'

export function getReservationPage(params) {
  return request({
    url: '/reservation/page',
    method: 'get',
    params
  })
}

export function getReservationById(id) {
  return request({
    url: `/reservation/${id}`,
    method: 'get'
  })
}

export function addReservation(data) {
  return request({
    url: '/reservation',
    method: 'post',
    data
  })
}

export function updateReservation(data) {
  return request({
    url: '/reservation',
    method: 'put',
    data
  })
}

export function deleteReservation(id) {
  return request({
    url: `/reservation/${id}`,
    method: 'delete'
  })
}

export function cancelReservation(id, remark) {
  return request({
    url: `/reservation/cancel/${id}`,
    method: 'post',
    params: { remark }
  })
}

export function getReservationsByRoomId(roomId) {
  return request({
    url: `/reservation/room/${roomId}`,
    method: 'get'
  })
}

export function checkRoomAvailable(params) {
  return request({
    url: '/reservation/check-available',
    method: 'get',
    params
  })
}
