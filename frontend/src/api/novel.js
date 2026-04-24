import request from './request'

export const listNovels = (params) => request.get('/novels', { params })
export const getNovel = (id) => request.get(`/novels/${id}`)
export const listChapters = (id) => request.get(`/novels/${id}/chapters`)

export const getOutline = (id) => request.get(`/novels/${id}/outline`)
export const saveOutline = (id, data) => request.put(`/novels/${id}/outline`, data)

export const listChapterVersions = (chapterId) => request.get(`/chapters/${chapterId}/versions`)
export const rollbackChapterVersion = (chapterId, versionNo) =>
  request.post(`/chapters/${chapterId}/versions/${versionNo}/rollback`)

