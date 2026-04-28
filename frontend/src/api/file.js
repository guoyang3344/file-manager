import request from '@/utils/request'

/**
 * 上传文件
 * @param {FormData} formData - 表单数据
 */
export function uploadFile(formData) {
  return request({
    url: '/file/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 获取当前用户的文件列表
 */
export function getUserFiles() {
  return request({
    url: '/file/list',
    method: 'get'
  })
}

/**
 * 管理员获取所有文件列表（分页）
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码
 * @param {number} params.pageSize - 每页数量
 * @param {string} params.keyword - 搜索关键词
 */
export function getFilePage(params) {
  return request({
    url: '/file/page',
    method: 'get',
    params
  })
}

/**
 * 删除文件
 * @param {number} id - 文件ID
 */
export function deleteFile(id) {
  return request({
    url: `/file/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除文件
 * @param {Array} ids - 文件ID数组
 */
export function deleteFiles(ids) {
  return request({
    url: '/file/batch',
    method: 'delete',
    data: ids
  })
}

/**
 * 下载文件
 * @param {string} url - 文件URL
 */
export function downloadFile(url) {
  const token = localStorage.getItem('token')
  const link = document.createElement('a')
  link.href = url
  link.target = '_blank'
  link.click()
}
