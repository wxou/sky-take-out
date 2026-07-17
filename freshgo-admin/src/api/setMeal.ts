import request from '@/utils/request'
/**
 *
 * 组合商品管理
 *
 **/

// 查询列表数据
export const getSetmealPage = (params: any) => {
  return request({
    url: '/product-bundle/page',
    method: 'get',
    params,
  },)
}

// 删除数据接口
export const deleteSetmeal = (ids: string) => {
  return request({
    url: '/product-bundle',
    method: 'delete',
    params: { ids }
  })
}

// 修改数据接口
export const editSetmeal = (params: any) => {
  return request({
    url: '/product-bundle',
    method: 'put',
    data: { ...params }
  })
}

// 新增数据接口
export const addSetmeal = (params: any) => {
  return request({
    url: '/product-bundle',
    method: 'post',
    data: { ...params }
  })
}

// 查询详情接口
export const querySetmealById = (id: string | (string | null)[]) => {
  return request({
    url: `/product-bundle/${id}`,
    method: 'get'
  })
}

// 批量上架禁售
export const setmealStatusByStatus = (params: any) => {
  return request({
    url: `/product-bundle/status/${params.status}`,
    method: 'post',
    params: { id: params.ids }
  })
}

//商品分类数据查询
export const dishCategoryList = (params: any) => {
  return request({
    url: `/product-category/list`,
    method: 'get',
    params: { ...params }
  })
}
