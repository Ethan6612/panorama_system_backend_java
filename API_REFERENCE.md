# 全景系统 API 接口清单

## 基础信息

- **Base URL**: `http://localhost:8000`
- **认证方式**: JWT Token (部分接口需要，在Header中携带)
- **响应格式**: JSON
- **技术栈**: Spring Boot 3.2.0 + Spring Security + JWT + MySQL + JPA

---

## 1. 用户认证模块 (/api/users)

### 1.1 用户登录
```
POST /api/users/login
Content-Type: application/json

Request Body:
{
  "username": "admin",
  "password": "123456"
}

Response:
{
  "code": "200",
  "msg": "登录成功",
  "data": {
    "userId": 1,
    "username": "admin",
    "role": "admin",
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```

### 1.2 用户退出
```
POST /api/users/logout
Authorization: Bearer {token}

Response:
{
  "code": "200",
  "msg": "退出成功",
  "data": null
}
```

### 1.3 获取用户列表
```
GET /api/users/list?role=&keyword=&page=1&pageSize=10

Query Parameters:
- role: 角色筛选(可选)
- keyword: 搜索关键词(可选)
- page: 页码(默认1)
- pageSize: 每页数量(默认10)

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "list": [...],
    "total": 100,
    "page": 1,
    "pageSize": 10
  }
}
```

### 1.4 创建用户
```
POST /api/users
Content-Type: application/json

Request Body:
{
  "username": "newuser",
  "password": "password123",
  "email": "user@example.com",
  "phone": "13800138000",
  "role": "user"
}

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "userId": 2,
    "username": "newuser"
  }
}
```

### 1.5 获取用户详情
```
GET /api/users/{userId}

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "userId": 1,
    "username": "admin",
    "email": "admin@example.com",
    "phone": "13800138000",
    "role": "admin"
  }
}
```

### 1.6 更新用户信息
```
PUT /api/users/{userId}
Content-Type: application/json

Request Body:
{
  "email": "newemail@example.com",
  "phone": "13900139000"
}

Response:
{
  "code": "200",
  "msg": "用户更新成功",
  "data": null
}
```

### 1.7 删除用户
```
DELETE /api/users/{userId}

Response:
{
  "code": "200",
  "msg": "用户删除成功",
  "data": null
}
```

### 1.8 设置用户权限
```
PUT /api/users/{userId}/permission
Content-Type: application/json

Request Body:
{
  "role": "admin"
}

Response:
{
  "code": "200",
  "msg": "权限设置成功",
  "data": null
}
```

---

## 2. 地点管理模块 (/api/panorama/locations)

### 2.1 获取地点列表
```
GET /api/panorama/locations

Response:
{
  "code": "200",
  "msg": "success",
  "data": [
    {
      "id": 1,
      "name": "天安门广场",
      "longitude": 116.397428,
      "latitude": 39.90923,
      "address": "北京市东城区长安街",
      "description": "北京著名景点",
      "preview_image": "/api/images/1",
      "panorama_id": 1
    }
  ]
}
```

### 2.2 创建地点
```
POST /api/panorama/locations
Content-Type: application/json

Request Body:
{
  "name": "故宫博物院",
  "longitude": 116.397026,
  "latitude": 39.918056,
  "address": "北京市东城区景山前街4号",
  "description": "明清皇家宫殿，世界文化遗产",
  "category": "全景图地点",
  "rating": 4.8
}

Response:
{
  "code": "200",
  "msg": "地点创建成功",
  "data": {
    "id": 7,
    "name": "故宫博物院",
    "panorama_id": null
  }
}
```

### 2.3 更新地点
```
PUT /api/panorama/locations/{id}
Content-Type: application/json

Request Body:
{
  "name": "故宫博物院(更新)",
  "description": "世界文化遗产",
  "longitude": 114.123,
  "latitude": 39.9180
}

Response:
{
  "code": "200",
  "msg": "地点更新成功",
  "data": {
    "id": 7
  }
}
```

### 2.4 删除地点
```
DELETE /api/panorama/locations/{id}

Response:
{
  "code": "200",
  "msg": "地点删除成功",
  "data": null
}
```

### 2.5 获取地点历史版本(时间机器)
```
GET /api/panorama/locations/{locationId}/history

Response:
{
  "code": "200",
  "msg": "success",
  "data": [
    {
      "version_id": 1,
      "location_id": 1,
      "snapshot_data": {...},
      "created_at": "2024-01-01T10:00:00"
    }
  ]
}
```

### 2.6 获取指定时间点的全景图
```
GET /api/panorama/locations/{locationId}/at-time?timestamp=2024-01-01T10:00:00

Query Parameters:
- timestamp: 时间点(ISO 8601格式)

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "panorama_id": 1,
    "location_id": 1,
    "timestamp": "2024-01-01T10:00:00",
    "image_url": "/api/images/1"
  }
}
```

### 2.7 获取可用的时间点列表
```
GET /api/panorama/locations/{locationId}/time-points

Response:
{
  "code": "200",
  "msg": "success",
  "data": [
    {
      "timestamp": "2024-01-01T10:00:00",
      "panorama_id": 1
    }
  ]
}
```

---

## 3. 图片管理模块 (/api/images)

### 3.1 上传图片
```
POST /api/images/upload
Content-Type: multipart/form-data

Form Data:
- file: [图片文件]
- image_type: thumbnail | preview | panorama
- user_id: [可选，用户ID，默认1]

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "imageId": 1,
    "filename": "example.jpg",
    "mimeType": "image/jpeg",
    "fileSize": 102400,
    "imageType": "THUMBNAIL",
    "createdAt": "2026-04-22T17:42:08"
  }
}
```

### 3.2 获取图片
```
GET /api/images/{imageId}

Response: 
Content-Type: image/jpeg
[二进制图片数据]
```

### 3.3 Base64上传图片
```
POST /api/images/upload-base64
Content-Type: application/json

Request Body:
{
  "base64_data": "data:image/jpeg;base64,/9j/4AAQ...",
  "image_type": "thumbnail",
  "user_id": 1
}

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "imageId": 1,
    "filename": "example.jpg",
    "mimeType": "image/jpeg",
    "fileSize": 102400,
    "imageType": "THUMBNAIL",
    "createdAt": "2026-04-22T17:42:08"
  }
}
```

### 3.4 批量上传图片
```
POST /api/images/upload-batch
Content-Type: multipart/form-data

Form Data:
- files: [多张图片文件]
- image_type: thumbnail | preview | panorama
- user_id: [可选，用户ID，默认1]

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "successCount": 5,
    "failedCount": 0,
    "total": 5,
    "images": [
      {
        "imageId": 1,
        "filename": "example1.jpg",
        "mimeType": "image/jpeg",
        "fileSize": 102400,
        "imageType": "THUMBNAIL"
      }
    ]
  }
}
```

---

## 4. 管理员模块 (/api/manager)

### 4.1 获取数据列表
```
GET /api/manager/data/list?status=all&keyword=&page=1&pageSize=10

Query Parameters:
- status: all | pending | published | rejected
- keyword: 搜索关键词(可选)
- page: 页码(默认1)
- pageSize: 每页数量(默认10)

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "name": "全景图数据001",
        "thumbnail": "/api/images/1",
        "shootTime": "2024-01-01T10:00:00",
        "location": "天安门广场",
        "status": "published",
        "statusText": "已发布"
      }
    ],
    "total": 100,
    "page": 1,
    "pageSize": 10
  }
}
```

### 4.2 审核数据
```
POST /api/manager/data/{dataId}/review?operator=admin
Content-Type: application/json

Request Body:
{
  "action": "approve",  // approve | reject
  "comment": "审核通过"
}

Response:
{
  "code": "200",
  "msg": "审核通过",
  "data": null
}
```

### 4.3 删除数据
```
DELETE /api/manager/data/{dataId}?operator=admin

Response:
{
  "code": "200",
  "msg": "删除成功",
  "data": null
}
```

### 4.4 管理员仪表盘统计信息
```
GET /api/manager/dashboard/stats

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "total_users": 100,
    "total_locations": 50,
    "total_panoramas": 200,
    "total_images": 500
  }
}
```

### 4.5 获取操作日志
```
GET /api/manager/monitor/logs?operator=&action_type=&start_time=&end_time=&page=1&pageSize=20

Query Parameters:
- operator: 操作者(可选)
- action_type: 操作类型(可选)
- start_time: 开始时间 yyyy-MM-dd HH:mm:ss(可选)
- end_time: 结束时间 yyyy-MM-dd HH:mm:ss(可选)
- page: 页码(默认1)
- pageSize: 每页数量(默认20)

Response:
{
  "code": "200",
  "msg": "success",
  "data": [
    {
      "id": 1,
      "action_type": "CREATE",
      "description": "创建用户",
      "result": "success",
      "created_at": "2024-01-01T10:00:00"
    }
  ]
}
```

### 4.6 批量删除地点
```
POST /api/manager/batch/delete-locations
Content-Type: application/json

Request Body:
{
  "location_ids": [1, 2, 3]
}

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "successCount": 3,
    "failedCount": 0,
    "failedIds": []
  }
}
```

### 4.7 批量发布全景图
```
POST /api/manager/batch/publish-panoramas
Content-Type: application/json

Request Body:
{
  "panorama_ids": [1, 2, 3]
}

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "successCount": 3,
    "failedCount": 0,
    "failedIds": []
  }
}
```

### 4.8 获取详细统计分析
```
GET /api/manager/analytics

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "user_growth": [...],
    "location_distribution": {...},
    "panorama_statistics": {...}
  }
}
```

---

## 5. 商铺管理模块 (/api)

### 5.1 获取商铺列表
```
GET /api/shop/list?page=1&pageSize=10&keyword=

Query Parameters:
- page: 页码(默认1)
- pageSize: 每页数量(默认10)
- keyword: 搜索关键词(可选)

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "username": "test_shop",
        "email": "shop@example.com",
        "province": "北京市",
        "city": "北京市",
        "district": "东城区",
        "size": "medium",
        "role": "admin",
        "roleText": "饭店",
        "status": true,
        "audit_status": "approved",
        "lastLoginTime": "2024-01-01 10:00:00"
      }
    ],
    "total": 50,
    "page": 1,
    "pageSize": 10
  }
}
```

### 5.2 创建商铺
```
POST /api/shop
Content-Type: application/json

Request Body:
{
  "username": "new_shop",
  "email": "newshop@example.com",
  "province": "上海市",
  "city": "上海市",
  "district": "黄浦区",
  "size": "small",
  "role": "user"
}

Response:
{
  "code": "200",
  "msg": "商铺创建成功，等待审核",
  "data": null
}
```

### 5.3 审核单个店铺
```
POST /api/admin/shop-audit/{shopId}/audit
Content-Type: application/json

Request Body:
{
  "action": "approve",  // approve | reject
  "remark": "资质齐全"
}

Response:
{
  "code": "200",
  "msg": "店铺审核通过成功",
  "data": null
}
```

### 5.4 批量审核店铺
```
POST /api/admin/shop-audit/batch-audit
Content-Type: application/json

Request Body:
{
  "shopIds": [1, 2, 3],
  "action": "approve"
}

Response:
{
  "code": "200",
  "msg": "批量审核完成",
  "data": {
    "successCount": 3,
    "failedIds": []
  }
}
```

### 5.5 获取商铺详情
```
GET /api/shop/{shopId}

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "id": 1,
    "username": "test_shop",
    "email": "shop@example.com",
    "province": "北京市",
    "city": "北京市",
    "district": "东城区"
  }
}
```

### 5.6 更新商铺信息
```
PUT /api/shop/{shopId}
Content-Type: application/json

Request Body:
{
  "email": "newshop@example.com",
  "province": "广东省",
  "city": "广州市"
}

Response:
{
  "code": "200",
  "msg": "商铺更新成功",
  "data": null
}
```

### 5.7 删除商铺
```
DELETE /api/shop/{shopId}

Response:
{
  "code": "200",
  "msg": "商铺删除成功",
  "data": null
}
```

### 5.8 更新商铺状态
```
PUT /api/shop/{shopId}/status
Content-Type: application/json

Request Body:
{
  "status": true
}

Response:
{
  "code": "200",
  "msg": "状态更新成功",
  "data": null
}
```

---

## 6. 政府执法模块 (/api/government)

### 6.1 获取任务列表
```
GET /api/government/tasks?status=pending&task_type=&priority=&assigned_to=&page=1&pageSize=10

Query Parameters:
- status: pending | in_progress | completed | cancelled (可选)
- task_type: inspection | enforcement | investigation (可选)
- priority: low | medium | high | urgent (可选)
- assigned_to: 指派人ID (可选)
- page: 页码(默认1)
- pageSize: 每页数量(默认10)

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "task_code": "TASK-20240101-001",
        "title": "食品安全检查",
        "description": "对辖区餐饮店进行检查",
        "task_type": "inspection",
        "priority": "high",
        "status": "pending",
        "longitude": 116.397428,
        "latitude": 39.90923,
        "address": "北京市东城区",
        "deadline": "2024-01-15 18:00:00",
        "created_at": "2024-01-01 10:00:00",
        "assigned_to": {
          "id": 1,
          "name": "张三",
          "department": "市场监管局"
        }
      }
    ],
    "total": 30,
    "page": 1,
    "pageSize": 10
  }
}
```

### 6.2 创建执法任务
```
POST /api/government/tasks?created_by=1
Content-Type: application/json

Request Body:
{
  "title": "环境卫生检查",
  "description": "检查街道卫生情况",
  "task_type": "inspection",
  "priority": "medium",
  "longitude": 116.407526,
  "latitude": 39.90403,
  "address": "北京市朝阳区",
  "assigned_to": 1,
  "deadline": "2024-01-20 18:00:00"
}

Response:
{
  "code": "200",
  "msg": "任务创建成功",
  "data": null
}
```

### 6.3 添加任务评论
```
POST /api/government/tasks/{taskId}/comments?created_by=1
Content-Type: application/json

Request Body:
{
  "content": "已完成现场检查，发现3处问题",
  "comment_type": "update"  // comment | update | note
}

Response:
{
  "code": "200",
  "msg": "评论添加成功",
  "data": null
}
```

### 6.4 获取地图任务点
```
GET /api/government/tasks/map?min_longitude=116.0&min_latitude=39.0&max_longitude=117.0&max_latitude=40.0&status=&task_type=

Query Parameters:
- min_longitude: 最小经度(必填)
- min_latitude: 最小纬度(必填)
- max_longitude: 最大经度(必填)
- max_latitude: 最大纬度(必填)
- status: 状态过滤(可选)
- task_type: 类型过滤(可选)

Response:
{
  "code": "200",
  "msg": "success",
  "data": [
    {
      "id": 1,
      "task_code": "TASK-20240101-001",
      "title": "食品安全检查",
      "task_type": "inspection",
      "priority": "high",
      "status": "pending",
      "longitude": 116.397428,
      "latitude": 39.90923,
      "address": "北京市东城区",
      "deadline": "2024-01-15",
      "assigned_to": "张三"
    }
  ]
}
```

### 6.5 政府用户登录
```
POST /api/government/login
Content-Type: application/json

Request Body:
{
  "username": "gov_admin",
  "password": "gov123"
}

Response:
{
  "code": "200",
  "msg": "登录成功",
  "data": {
    "userId": 1,
    "username": "gov_admin",
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```

### 6.6 获取任务详情
```
GET /api/government/tasks/{taskId}

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "id": 1,
    "title": "食品安全检查",
    "description": "对辖区餐饮店进行检查",
    "task_type": "inspection",
    "priority": "high",
    "status": "pending"
  }
}
```

### 6.7 更新任务
```
PUT /api/government/tasks/{taskId}?userId=1
Content-Type: application/json

Request Body:
{
  "title": "更新后的任务标题",
  "status": "in_progress"
}

Response:
{
  "code": "200",
  "msg": "任务更新成功",
  "data": null
}
```

### 6.8 政府执法端仪表盘
```
GET /api/government/dashboard

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "total_tasks": 100,
    "pending_tasks": 20,
    "in_progress_tasks": 30,
    "completed_tasks": 50
  }
}
```

### 6.9 获取任务评论列表
```
GET /api/government/tasks/{taskId}/comments

Response:
{
  "code": "200",
  "msg": "success",
  "data": [
    {
      "id": 1,
      "content": "已完成现场检查",
      "comment_type": "update",
      "created_at": "2024-01-01T10:00:00",
      "author": "张三",
      "department": "市场监管局"
    }
  ]
}
```

### 6.10 获取任务历史记录
```
GET /api/government/tasks/{taskId}/history

Response:
{
  "code": "200",
  "msg": "success",
  "data": [
    {
      "id": 1,
      "action": "assign",
      "description": "任务分配给用户",
      "old_status": "pending",
      "new_status": "in_progress",
      "created_at": "2024-01-01T10:00:00",
      "operator": "张三"
    }
  ]
}
```

### 6.11 获取任务统计数据
```
GET /api/government/tasks/statistics

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "total_tasks": 100,
    "status_distribution": {
      "pending": 20,
      "in_progress": 30,
      "completed": 50
    },
    "priority_distribution": {
      "high": 10,
      "medium": 60,
      "low": 30
    },
    "total_comments": 200
  }
}
```

### 6.12 删除任务
```
DELETE /api/government/tasks/{taskId}

Response:
{
  "code": "200",
  "msg": "任务删除成功",
  "data": null
}
```

### 6.13 分配任务
```
POST /api/government/tasks/{taskId}/assign?assignedBy=1
Content-Type: application/json

Request Body:
{
  "assigned_to": 2
}

Response:
{
  "code": "200",
  "msg": "任务分配成功",
  "data": null
}
```

---

## 7. 用户交互模块 (/api/interaction)

### 7.1 收藏全景图
```
POST /api/interaction/favorites/{panoramaId}
Authorization: Bearer {token}

Response:
{
  "code": "200",
  "msg": "收藏成功",
  "data": null
}
```

### 7.2 取消收藏
```
DELETE /api/interaction/favorites/{panoramaId}
Authorization: Bearer {token}

Response:
{
  "code": "200",
  "msg": "取消收藏成功",
  "data": null
}
```

### 7.3 获取用户收藏列表
```
GET /api/interaction/favorites?page=1&pageSize=10
Authorization: Bearer {token}

Query Parameters:
- page: 页码(默认1)
- pageSize: 每页数量(默认10)

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "panorama_id": 1,
        "panorama_name": "天安门广场",
        "thumbnail": "/api/images/1",
        "created_at": "2024-01-01T10:00:00"
      }
    ],
    "total": 20,
    "page": 1,
    "pageSize": 10
  }
}
```

---

## 8. 性能监控模块 (/api/manager/monitor)

### 8.1 获取性能监控数据
```
GET /api/manager/monitor/performance?timeRange=24h&metric_type=&hours=24
Authorization: Bearer {token}

Query Parameters:
- timeRange: 时间范围 1h | 24h | 7d | 30d (可选)
- metric_type: 指标类型 cpu | memory (可选)
- hours: 小时数(默认24)

Response:
{
  "code": "200",
  "msg": "success",
  "data": [
    {
      "timestamp": "2024-01-01T10:00:00",
      "cpu_usage": 45.2,
      "memory_usage": 62.8,
      "disk_usage": 55.0
    }
  ]
}
```

### 8.2 获取服务状态列表
```
GET /api/manager/monitor/services
Authorization: Bearer {token}

Response:
{
  "code": "200",
  "msg": "success",
  "data": [
    {
      "service_name": "数据库服务",
      "status": "running",
      "uptime": "99.9%",
      "last_check": "2024-01-01T10:00:00"
    }
  ]
}
```

### 8.3 获取系统告警信息
```
GET /api/manager/monitor/alerts
Authorization: Bearer {token}

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "total_alerts": 3,
    "critical": 1,
    "warning": 2,
    "alerts": [
      {
        "level": "critical",
        "message": "CPU使用率超过90%",
        "timestamp": "2024-01-01T10:00:00"
      }
    ]
  }
}
```

### 8.4 获取监控配置
```
GET /api/manager/monitor/config
Authorization: Bearer {token}

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "cpu_threshold": 80,
    "memory_threshold": 85,
    "check_interval": 60
  }
}
```

### 8.5 更新监控配置
```
PUT /api/manager/monitor/config
Authorization: Bearer {token}
Content-Type: application/json

Request Body:
{
  "cpu_threshold": 85,
  "memory_threshold": 90,
  "check_interval": 120
}

Response:
{
  "code": "200",
  "msg": "配置更新成功",
  "data": null
}
```

### 8.6 获取系统详细信息
```
GET /api/manager/monitor/system/info
Authorization: Bearer {token}

Response:
{
  "code": "200",
  "msg": "success",
  "data": {
    "os_name": "Windows 11",
    "os_version": "10.0",
    "cpu_cores": 8,
    "total_memory": "16GB",
    "jvm_version": "17.0.1"
  }
}
```

### 8.7 获取指定服务的运行日志
```
GET /api/manager/monitor/service-logs?service_name=database&limit=100&level=ERROR
Authorization: Bearer {token}

Query Parameters:
- service_name: 服务名称(必填)
- limit: 日志条数(默认100)
- level: 日志级别 DEBUG | INFO | WARN | ERROR (可选)

Response:
{
  "code": "200",
  "msg": "success",
  "data": [
    {
      "timestamp": "2024-01-01T10:00:00",
      "level": "ERROR",
      "message": "数据库连接超时",
      "service": "database"
    }
  ]
}
```

### 8.8 性能数据收集 (自动定时任务)
```
定时任务: 每60秒自动执行
功能: 收集CPU使用率、内存使用率等系统指标
存储: system_performance表
保留: 最近30天数据
```

---

## 错误响应格式

所有错误响应统一格式:

```json
{
  "code": "400",
  "msg": "错误描述信息",
  "data": null
}
```

常见错误码:
- `200`: 成功
- `400`: 请求参数错误
- `401`: 未授权(Token无效或过期)
- `403`: 禁止访问(权限不足)
- `404`: 资源不存在
- `500`: 服务器内部错误

---

## 注意事项

1. **Token认证**: 除登录接口外,其他接口建议在Header中携带JWT Token
   ```
   Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
   ```

2. **图片存储**: 当前实现将图片存储在数据库LONGBLOB字段,生产环境建议使用文件系统或OSS

3. **密码加密**: 已使用BCrypt进行密码加密,确保安全性

4. **IP地址**: 操作日志中的IP地址应从HttpServletRequest获取真实客户端IP

5. **分页参数**: 所有列表接口都支持分页,page从1开始,pageSize默认10

6. **跨域配置**: 已配置CORS允许跨域访问,可根据实际需求调整允许的域名

7. **事务管理**: Service层方法已添加@Transactional注解,确保数据一致性

8. **参数验证**: 使用Jakarta Validation进行请求参数验证,不符合规则会返回400错误

---

**文档版本**: v2.0  
**最后更新**: 2026-04-27  
**维护者**: 开发团队  
**更新说明**: 新增用户交互模块、性能监控API接口、服务状态监控等功能
