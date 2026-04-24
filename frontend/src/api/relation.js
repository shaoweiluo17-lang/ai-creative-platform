import request from './request'

export const listRelations = (chapterId) => request.get(`/chapters/${chapterId}/relations`)
export const bindRelation = (chapterId, data) => request.post(`/chapters/${chapterId}/relations`, data)
export const unbindRelation = (chapterId, relationId) =>
  request.delete(`/chapters/${chapterId}/relations/${relationId}`)
