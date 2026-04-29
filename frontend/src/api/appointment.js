import request from '@/utils/request'

export function getAppointments() {
  return request.get('/appointments')
}

export function getAppointmentById(id) {
  return request.get(`/appointments/${id}`)
}

export function getAppointmentsByPetId(petId) {
  return request.get(`/appointments/pet/${petId}`)
}

export function getAppointmentsByDoctorId(doctorId) {
  return request.get(`/appointments/doctor/${doctorId}`)
}

export function getAppointmentsByDate(date) {
  return request.get(`/appointments/date/${date}`)
}

export function getAppointmentsByStatus(status) {
  return request.get(`/appointments/status/${status}`)
}

export function createAppointment(data) {
  return request.post('/appointments', data)
}

export function updateAppointmentStatus(id, status) {
  return request.put(`/appointments/${id}/status?status=${status}`)
}

export function deleteAppointment(id) {
  return request.delete(`/appointments/${id}`)
}
