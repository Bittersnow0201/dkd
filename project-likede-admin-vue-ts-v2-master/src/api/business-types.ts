import request from '@/utils/request'
import { BusinessType, BusinessTypeModelView, BusinessTypePageModelView } from '@/entity/business-type'

export const defaultBusinessType: BusinessType = {
  id: 0,
  name: '',
  nodeCount: 0
}

export const defaultBusinessTypeModelView: BusinessTypeModelView = {
  name: ''
}

export const defaultBusinessTypePageModelView: BusinessTypePageModelView = {
  pageIndex: 1,
  pageSize: 10,
  name: undefined
}

export const searchBusinessType = (params: BusinessTypePageModelView) =>
  request({
    url: '/api/vm-service/businessType/search',
    method: 'get',
    params
  })

export const getBusinessType = (id: number) =>
  request({
    url: `/api/vm-service/businessType/${id}`,
    method: 'get'
  })

export const createBusinessType = (data: BusinessTypeModelView) =>
  request({
    url: '/api/vm-service/businessType',
    method: 'post',
    data
  })

export const editBusinessType = (id: number, data: BusinessTypeModelView) =>
  request({
    url: `/api/vm-service/businessType/${id}`,
    method: 'put',
    data
  })

export const removeBusinessType = (id: number) =>
  request({
    url: `/api/vm-service/businessType/${id}`,
    method: 'delete'
  })
