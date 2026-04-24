import request from './request'

export const listSyncTasks = (params) => request.get('/sync/tasks', { params })
export const triggerSyncTask = (data) => request.post('/sync/tasks/trigger', data)
