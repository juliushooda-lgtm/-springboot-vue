import request from './request'

/**
 * 商品相关API
 */

// 获取商品列表
export const getProductList = (params) => {
  return request({
    url: '/products',
    method: 'get',
    params
  })
}

// 获取热门商品
export const getHotProducts = (params) => {
  return request({
    url: '/products/hot',
    method: 'get',
    params
  })
}

// 获取商品详情
export const getProductDetail = (id) => {
  return request({
    url: `/products/${id}`,
    method: 'get'
  })
}

// 发布商品
export const publishProduct = (data) => {
  return request({
    url: '/products',
    method: 'post',
    data
  })
}

// 更新商品
export const updateProduct = (id, data) => {
  return request({
    url: `/products/${id}`,
    method: 'put',
    data
  })
}

// 删除商品
export const deleteProduct = (id) => {
  return request({
    url: `/products/${id}`,
    method: 'delete'
  })
}

// 点赞商品
export const likeProduct = (id) => {
  return request({
    url: `/products/${id}/like`,
    method: 'post'
  })
}

// 取消点赞
export const unlikeProduct = (id) => {
  return request({
    url: `/products/${id}/like`,
    method: 'delete'
  })
}

// 收藏商品
export const favoriteProduct = (id) => {
  return request({
    url: `/products/${id}/favorite`,
    method: 'post'
  })
}

// 取消收藏
export const unfavoriteProduct = (id) => {
  return request({
    url: `/products/${id}/favorite`,
    method: 'delete'
  })
}

// 获取商品分类
export const getCategories = () => {
  return request({ url: '/categories', method: 'get' })
}

// 获取我的发布
export const getMyProducts = (params) => {
  return request({ url: '/products/my', method: 'get', params })
}

// 获取我的收藏
export const getMyFavorites = (params) => {
  return request({ url: '/products/favorites', method: 'get', params })
}

// 上传图片
export const uploadImage = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/upload/image',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
