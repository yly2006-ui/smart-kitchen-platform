import request from "@/utils/request";

// 新增轮播图
export const addBanner = (data: any) => {
  return request({
    url: "/api/admin/v1/banners",
    method: "post",
    data,
  });
};

// 轮播图列表
export const getBanners = () => {
  return request({
    url: "/api/admin/v1/banners",
    method: "get",
  });
};

// 轮播图详情
export const getBanner = (id: string) => {
  return request({
    url: `/api/admin/v1/banners/${id}`,
    method: "get",
  });
};

// 编辑轮播图
export const updateBanner = (data: any) => {
  return request({
    url: `/api/admin/v1/banners`,
    method: "put",
    data,
  });
};

// 删除轮播图
export const deleteBanner = (id: string) => {
  return request({
    url: `/api/admin/v1/banners/${id}`,
    method: "delete",
  });
};

// 上架/下架轮播图
export const bannerStatus = (id: string, status: string) => {
  return request({
    url: `/api/admin/v1/banners/${id}/status?status=${status}`,
    method: "put"
  });
};

// 移动轮播图排序
export const moveBannerSort = (id: string, data: any) => {
  return request({
    url: `/api/admin/v1/banners/${id}/move?direction=${data.direction}`,
    method: "put",
  });
};


//后台上传图片资源
//参数类型：content-type:multipart/form-data
export const uploadImage = (data: any) => {
  return request({
    url: '/api/admin/v1/media-assets/images',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}