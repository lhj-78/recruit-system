export const STATUS = {
  applied: ['已投递', 'info'],
  viewed: ['已查看', 'primary'],
  shortlisted: ['初筛通过', 'success'],
  interviewing: ['面试中', 'warning'],
  interview: ['面试中', 'warning'],
  hired: ['已录用', 'success'],
  rejected: ['已拒绝', 'danger'],
  pending: ['待审核', 'warning'],
  confirmed: ['已确认', 'success'],
  declined: ['已拒绝', 'danger'],
  accepted: ['已接受', 'success'],
  draft: ['草稿', 'info'],
  published: ['已发布', 'success'],
  unpublished: ['已下架', 'info'],
  approved: ['已通过', 'success'],
  active: ['正常', 'success'],
  disabled: ['已禁用', 'danger'],
}

export function statusText(s) {
  return STATUS[s]?.[0] || s
}

export function statusType(s) {
  return STATUS[s]?.[1] || 'info'
}

// ---------------- 投递状态（求职者端） ----------------
export const APPLICANT_STATUS = {
  pending: ['待查看', 'warning'],
  viewed: ['已查看', 'primary'],
  // 初选通过为企业内部进度，求职者端统一展示为「已查看」
  shortlisted: ['已查看', 'primary'],
  interview: ['面试邀约', 'warning'],
  hired: ['已录用', 'success'],
  rejected: ['已拒绝', 'danger'],
}

// ---------------- 投递状态（企业端） ----------------
export const RECRUITER_STATUS = {
  pending: ['待查看', 'warning'],
  viewed: ['已查看', 'primary'],
  shortlisted: ['初选通过', 'success'],
  interview: ['面试邀约', 'warning'],
  hired: ['已录用', 'success'],
  rejected: ['未录用', 'danger'],
}

export function applicantStatusText(s) {
  return APPLICANT_STATUS[s]?.[0] || s
}

export function applicantStatusType(s) {
  return APPLICANT_STATUS[s]?.[1] || 'info'
}

export function recruiterStatusText(s) {
  return RECRUITER_STATUS[s]?.[0] || s
}

export function recruiterStatusType(s) {
  return RECRUITER_STATUS[s]?.[1] || 'info'
}
