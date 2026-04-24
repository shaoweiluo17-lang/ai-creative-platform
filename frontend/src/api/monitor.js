import request from './request'

export const getMonitorOverview = (params) => request.get('/monitor/overview', { params })
export const getMonitorLogs = (params) => request.get('/monitor/logs', { params })
export const getCallCountTrend = (params) => request.get('/monitor/trends/call-count', { params })
export const getLatencyTrend = (params) => request.get('/monitor/trends/latency', { params })

export const getMonitorExportUrl = (params = {}) => {
  const query = new URLSearchParams(params).toString()
  return query ? `/api/monitor/logs/export?${query}` : '/api/monitor/logs/export'
}

