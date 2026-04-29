import request from '@/utils/request'

export function getMedicalRecords() {
  return request.get('/medical-records')
}

export function getMedicalRecordById(id) {
  return request.get(`/medical-records/${id}`)
}

export function getMedicalRecordsByPetId(petId) {
  return request.get(`/medical-records/pet/${petId}`)
}

export function getMedicalRecordsByDoctorId(doctorId) {
  return request.get(`/medical-records/doctor/${doctorId}`)
}

export function getMedicalRecordsByStatus(status) {
  return request.get(`/medical-records/status/${status}`)
}

export function createMedicalRecord(data) {
  return request.post('/medical-records', data)
}

export function updateMedicalRecord(id, data) {
  return request.put(`/medical-records/${id}`, data)
}

export function updateMedicalRecordStatus(id, status) {
  return request.put(`/medical-records/${id}/status?status=${status}`)
}
