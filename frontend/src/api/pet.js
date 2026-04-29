import request from '@/utils/request'

export function getPetOwners() {
  return request.get('/api/public/pet-owners')
}

export function getPetOwnerById(id) {
  return request.get(`/api/public/pet-owners/${id}`)
}

export function getPetsByOwnerId(ownerId) {
  return request.get(`/api/public/pets/owner/${ownerId}`)
}

export function getPets() {
  return request.get('/api/public/pets')
}

export function getPetById(id) {
  return request.get(`/api/public/pets/${id}`)
}
