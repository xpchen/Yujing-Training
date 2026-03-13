import client from "./internal/httpClient";

const EXAM_PREFIX = "/backend/v1/exam";

// 考试
export function examIndex(
  page: number,
  size: number,
  title?: string,
  state?: number
) {
  return client.get(`${EXAM_PREFIX}/exam/index`, {
    page,
    size,
    title: title || "",
    state: state ?? "",
  });
}

export function examDetail(id: string) {
  return client.get(`${EXAM_PREFIX}/exam/detail`, { id });
}

export function examSave(body: any) {
  return client.post(`${EXAM_PREFIX}/exam/save`, body);
}

export function examDelete(ids: string[]) {
  return client.post(`${EXAM_PREFIX}/exam/delete`, { ids });
}

// 组卷规则
export function paperRuleIndex(page: number, size: number, title?: string) {
  return client.get(`${EXAM_PREFIX}/paper-rule/index`, {
    page,
    size,
    title: title || "",
  });
}

export function paperRuleList() {
  return client.get(`${EXAM_PREFIX}/paper-rule/list`, {});
}

export function paperRuleDetail(id: string) {
  return client.get(`${EXAM_PREFIX}/paper-rule/detail`, { id });
}

export function paperRuleSave(body: any) {
  return client.post(`${EXAM_PREFIX}/paper-rule/save`, body);
}

export function paperRuleDelete(ids: string[]) {
  return client.post(`${EXAM_PREFIX}/paper-rule/delete`, { ids });
}

// 题库
export function quRepoIndex(page: number, size: number, title?: string) {
  return client.get(`${EXAM_PREFIX}/qu-repo/index`, {
    page,
    size,
    title: title || "",
  });
}

export function quRepoList() {
  return client.get(`${EXAM_PREFIX}/qu-repo/list`, {});
}

export function quRepoDetail(id: string) {
  return client.get(`${EXAM_PREFIX}/qu-repo/detail`, { id });
}

export function quRepoSave(body: any) {
  return client.post(`${EXAM_PREFIX}/qu-repo/save`, body);
}

export function quRepoDelete(ids: string[]) {
  return client.post(`${EXAM_PREFIX}/qu-repo/delete`, { ids });
}

// 题目
export function quIndex(
  page: number,
  size: number,
  quType?: number,
  content?: string,
  repoIds?: string
) {
  return client.get(`${EXAM_PREFIX}/qu/index`, {
    page,
    size,
    qu_type: quType ?? "",
    content: content || "",
    repo_ids: repoIds || "",
  });
}

export function quDetail(id: string) {
  return client.get(`${EXAM_PREFIX}/qu/detail`, { id });
}

export function quSave(body: any) {
  return client.post(`${EXAM_PREFIX}/qu/save`, body);
}

export function quDelete(ids: string[]) {
  return client.post(`${EXAM_PREFIX}/qu/delete`, { ids });
}

// 答卷
export function paperIndex(
  page: number,
  size: number,
  examId?: string,
  userId?: number
) {
  return client.get(`${EXAM_PREFIX}/paper/index`, {
    page,
    size,
    exam_id: examId || "",
    user_id: userId ?? "",
  });
}

export function paperDetail(id: string) {
  return client.get(`${EXAM_PREFIX}/paper/detail`, { id });
}

export function paperDetailFull(id: string) {
  return client.get(`${EXAM_PREFIX}/paper/paper-detail`, { id });
}

export function paperResult(id: string) {
  return client.get(`${EXAM_PREFIX}/paper/paper-result`, { id });
}

export function paperHandExam(id: string) {
  return client.post(`${EXAM_PREFIX}/paper/hand-exam`, { id });
}

export function paperDelete(ids: string[]) {
  return client.post(`${EXAM_PREFIX}/paper/delete`, { ids });
}
