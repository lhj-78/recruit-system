# 投递管理接口文档

本文档覆盖「求职者端 - 我的投递」与「企业端 - 收到的简历」两个页面使用的后端接口。

- 服务地址：`http://localhost:8080`
- 接口前缀：`/api`
- 数据格式：`application/json`
- 时间格式：`yyyy-MM-dd HH:mm:ss`，日期格式：`yyyy-MM-dd`

---

## 1. 通用约定

### 1.1 鉴权

除公开接口外，所有请求需在 Header 中携带 JWT：

```
Authorization: Bearer <token>
```

Token 通过 `POST /api/auth/login` 获取，角色取值：`jobseeker`（求职者）、`enterprise`（企业）、`admin`（管理员）。

### 1.2 统一响应

成功：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

失败时 HTTP 状态码与 `code` 一致，`data` 为 `null`：

```json
{
  "code": 409,
  "message": "您已投递过该职位",
  "data": null
}
```

### 1.3 错误码

| code | 含义 |
| --- | --- |
| 400 | 参数错误（如非法状态） |
| 401 | 未登录 / Token 失效 |
| 403 | 无权限（角色不符） |
| 404 | 资源不存在 / 无归属 |
| 409 | 冲突（重复投递等） |
| 500 | 服务器错误 |

---

## 2. 投递状态说明

数据库状态值（`application.status`）：

| 状态值 | 求职者端展示 | 企业端展示 | 含义 |
| --- | --- | --- | --- |
| `pending` | 待查看 | 待查看 | 已投递，企业未打开 |
| `viewed` | 已查看 | 已查看 | 企业已打开简历 |
| `shortlisted` | 已查看 | 初选通过 | 企业初筛通过（仅企业侧进度） |
| `interview` | 面试邀约 | 面试邀约 | 已安排面试 |
| `hired` | 已录用 | 已录用 | 面试通过并录用 |
| `rejected` | 已拒绝 | 未录用 | 淘汰或面试未通过 |

流转规则：

```
pending ──查看简历──> viewed ──初选通过──> shortlisted ──安排面试──> interview ──录用──> hired
   │                    │                     │                       │
   └────────淘汰────────┴─────────────────────┘                       └──未录用──> rejected
```

> 说明：`PUT /api/enterprise/applications/{id}/status` 允许直接设置 `viewed`、`shortlisted`、`interview`、`rejected`、`hired`，后端不强制前置状态。

---

## 3. 求职者端接口

### 3.1 查询我的投递列表

- **接口**：`GET /api/student/applications`
- **权限**：`jobseeker`
- **请求参数**：无
- **说明**：返回当前求职者的全部投递记录，按投递时间倒序；同时补充职位薪资、工作地点、职位类别，用于卡片展示。

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 12,
      "jobId": 5,
      "jobTitle": "Java 后端开发工程师",
      "companyId": 3,
      "companyName": "星辰科技",
      "jobseekerId": 2,
      "jobseekerName": "张三",
      "jobseekerMajor": "计算机科学与技术",
      "resumeSnapshot": "{\"education\":[],\"projects\":[]}",
      "status": "viewed",
      "rejectReason": null,
      "viewedAt": "2026-12-03 10:20:00",
      "createdAt": "2026-12-02 18:30:00",
      "updatedAt": "2026-12-03 10:20:00",
      "deletedAt": null,
      "salary": "10K-15K · 14薪",
      "location": "杭州",
      "category": "技术研发"
    }
  ]
}
```

### 3.2 投递职位

- **接口**：`POST /api/jobs/{jobId}/apply`
- **权限**：`jobseeker`
- **请求体**：无
- **说明**：投递成功后创建投递记录，状态为 `pending`，并写入状态流转日志与操作日志。
- **业务校验**：
  - 仅求职者可投递，否则 `403`
  - 职位不存在或未发布（非 `published`），返回 `404`
  - 同一求职者对同一职位重复投递，返回 `409`：`您已投递过该职位`
  - 可投递不同企业的多个职位

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 13,
    "jobId": 5,
    "jobTitle": "Java 后端开发工程师",
    "companyId": 3,
    "companyName": "星辰科技",
    "jobseekerId": 2,
    "jobseekerName": "张三",
    "jobseekerMajor": "计算机科学与技术",
    "status": "pending",
    "createdAt": "2026-12-03 11:00:00"
  }
}
```

### 3.3 查询投递状态流转日志

- **接口**：`GET /api/applications/{applicationId}/status-logs`
- **权限**：该投递所属求职者 / 该投递所属企业 / `admin`
- **请求参数**：无
- **说明**：按创建时间升序返回；企业或求职者越权访问返回 `403`，投递不存在返回 `404`。

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "applicationId": 12,
      "fromStatus": null,
      "toStatus": "pending",
      "operatorId": 2,
      "operatorRole": "jobseeker",
      "remark": "投递职位：Java 后端开发工程师",
      "createdAt": "2026-12-02 18:30:00"
    },
    {
      "id": 2,
      "applicationId": 12,
      "fromStatus": "pending",
      "toStatus": "viewed",
      "operatorId": 3,
      "operatorRole": "enterprise",
      "remark": null,
      "createdAt": "2026-12-03 10:20:00"
    }
  ]
}
```

---

## 4. 企业端接口

### 4.1 查询收到的简历

- **接口**：`GET /api/enterprise/applications`
- **权限**：`enterprise`
- **请求参数**：无
- **说明**：返回当前企业的全部投递记录，按投递时间倒序；同时补充职位薪资、工作地点、职位类别。

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 12,
      "jobId": 5,
      "jobTitle": "Java 后端开发工程师",
      "companyId": 3,
      "companyName": "星辰科技",
      "jobseekerId": 2,
      "jobseekerName": "张三",
      "jobseekerMajor": "计算机科学与技术",
      "status": "shortlisted",
      "rejectReason": null,
      "viewedAt": "2026-12-03 10:20:00",
      "createdAt": "2026-12-02 18:30:00",
      "salary": "10K-15K · 14薪",
      "location": "杭州",
      "category": "技术研发"
    }
  ]
}
```

### 4.2 查看候选人简历

- **接口**：`GET /api/enterprise/students/{jobseekerId}/resume`
- **权限**：`enterprise`
- **说明**：返回候选人账号信息与在线简历。前端在企业端打开简历时，若该投递为 `pending`，会调用 4.3 将状态更新为 `viewed`。

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 2,
    "username": "student002",
    "role": "jobseeker",
    "name": "张三",
    "email": "zhangsan@example.com",
    "phone": "13800000002",
    "status": "active",
    "createdAt": "2026-11-01 09:00:00",
    "jobseeker": {
      "realName": "张三",
      "gender": "男",
      "birthDate": "2002-05-01",
      "phone": "13800000002",
      "email": "zhangsan@example.com",
      "currentCity": "杭州",
      "educationLevel": "本科",
      "school": "浙江大学",
      "major": "计算机科学与技术",
      "graduationYear": "2026",
      "workYears": 0,
      "currentStatus": "student",
      "intentionJob": "Java 后端开发",
      "intentionCity": "杭州",
      "intentionSalary": "10K-15K",
      "skills": "Java、Spring Boot、MySQL",
      "selfEvaluation": "学习能力强",
      "completionRate": 80
    },
    "resume": {
      "gender": "男",
      "skills": "Java、Spring Boot、MySQL",
      "selfEvaluation": "学习能力强",
      "intention": {
        "jobType": "Java 后端开发",
        "city": "杭州",
        "salary": "10K-15K"
      },
      "education": [
        { "school": "浙江大学", "major": "计算机科学与技术", "degree": "本科", "start": "2022-09", "end": "2026-06" }
      ],
      "projects": [
        { "name": "校园招聘系统", "desc": "基于 Spring Boot + Vue 实现" }
      ],
      "workExperiences": [
        { "company": "某科技公司", "role": "后端实习生", "desc": "参与订单服务开发" }
      ]
    }
  }
}
```

### 4.3 更新投递状态

- **接口**：`PUT /api/enterprise/applications/{applicationId}/status`
- **权限**：`enterprise`（仅限本企业投递）
- **请求体**

```json
{
  "status": "shortlisted"
}
```

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| status | string | 是 | `viewed` / `shortlisted` / `interview` / `rejected` / `hired` |

- **说明**：
  - 投递不存在或不属于当前企业，返回 `404`
  - 非法状态返回 `400`
  - 更新为 `viewed` 时，若首次查看则写入 `viewedAt`
  - 同时写入状态流转日志与操作日志

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 12,
    "jobTitle": "Java 后端开发工程师",
    "companyName": "星辰科技",
    "jobseekerName": "张三",
    "status": "shortlisted",
    "viewedAt": "2026-12-03 10:20:00",
    "updatedAt": "2026-12-03 11:05:00"
  }
}
```

### 4.4 安排面试

- **接口**：`POST /api/enterprise/interviews`
- **权限**：`enterprise`（仅限本企业投递）
- **说明**：创建面试记录，并将对应投递状态置为 `interview`，同时写入日志。

**请求体**

```json
{
  "applicationId": 12,
  "time": "2026-12-10 10:00:00",
  "type": "online",
  "address": "腾讯会议 123-456-789",
  "round": "第一轮",
  "interviewer": "王经理"
}
```

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| applicationId | long | 是 | 投递 ID |
| time | string | 否 | 面试时间 |
| type | string | 否 | `online` / `offline`，兼容 `线上` / `线下` |
| address | string | 否 | 面试地址或会议链接 |
| round | string | 否 | 面试轮次，默认「第一轮」 |
| interviewer | string | 否 | 面试官 |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 6,
    "applicationId": 12,
    "interviewTime": "2026-12-10 10:00:00",
    "type": "online",
    "address": "腾讯会议 123-456-789",
    "round": "第一轮",
    "interviewer": "王经理",
    "status": "pending",
    "jobTitle": "Java 后端开发工程师",
    "studentName": "张三",
    "companyName": "星辰科技",
    "createdAt": "2026-12-03 11:10:00"
  }
}
```

### 4.5 发放 Offer

- **接口**：`POST /api/enterprise/offers`
- **权限**：`enterprise`（仅限本企业投递）
- **说明**：创建 Offer 记录，不改变投递状态；写入操作日志。

**请求体**

```json
{
  "applicationId": 12,
  "salary": "12K · 14薪",
  "description": "欢迎加入星辰科技",
  "entryDate": "2026-07-01",
  "expireAt": "2026-12-20 18:00:00"
}
```

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 4,
    "applicationId": 12,
    "salary": "12K · 14薪",
    "description": "欢迎加入星辰科技",
    "entryDate": "2026-07-01",
    "expireAt": "2026-12-20 18:00:00",
    "status": "pending",
    "jobTitle": "Java 后端开发工程师",
    "studentName": "张三",
    "companyName": "星辰科技",
    "createdAt": "2026-12-03 11:15:00"
  }
}
```

---

## 5. 关联接口

以下接口用于同一业务链路，页面暂未直接调用，供联调参考。

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/enterprise/interviews` | enterprise | 企业面试列表 |
| GET | `/api/enterprise/offers` | enterprise | 企业 Offer 列表 |
| GET | `/api/student/interviews` | jobseeker | 求职者面试通知 |
| GET | `/api/student/offers` | jobseeker | 求职者 Offer 列表 |
| GET | `/api/admin/operation-logs` | admin | 操作审计日志（`module`、`action`、`limit`） |

---

## 6. 数据模型

### 6.1 Application（投递记录）

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | long | 投递 ID |
| jobId | long | 职位 ID |
| jobTitle | string | 职位名称快照 |
| companyId | long | 企业用户 ID |
| companyName | string | 企业名称快照 |
| jobseekerId | long | 求职者用户 ID |
| jobseekerName | string | 求职者姓名快照 |
| jobseekerMajor | string | 求职者专业快照 |
| resumeSnapshot | string | 投递时的简历 JSON 快照 |
| status | string | 投递状态，见第 2 节 |
| rejectReason | string | 淘汰/未录用原因 |
| viewedAt | datetime | 企业首次查看时间 |
| createdAt | datetime | 投递时间 |
| updatedAt | datetime | 更新时间 |
| salary | string | 职位薪资展示文本（非数据库字段） |
| location | string | 工作地点（非数据库字段） |
| category | string | 职位类别（非数据库字段） |

### 6.2 ApplicationStatusLog（投递状态日志）

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | long | 日志 ID |
| applicationId | long | 投递 ID |
| fromStatus | string | 原状态，首次投递为 `null` |
| toStatus | string | 新状态 |
| operatorId | long | 操作人 ID |
| operatorRole | string | `jobseeker` / `enterprise` / `admin` |
| remark | string | 备注 |
| createdAt | datetime | 流转时间 |
