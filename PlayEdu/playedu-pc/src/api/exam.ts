import client from "./internal/httpClient";

/** 可参加考试列表 */
export function listExams() {
  return client.get("/api/v1/exam/list", {});
}

/** 答卷分页 exam_id 可选 */
export function paperIndex(params: {
  page?: number;
  size?: number;
  exam_id?: string;
}) {
  return client.get("/api/v1/exam/paper/index", params);
}

/** 创建试卷 */
export function createPaper(examId: string) {
  return client.post("/api/v1/exam/paper/create-paper", { examId });
}

/** 试卷详情 */
export function paperDetail(id: string) {
  return client.get("/api/v1/exam/paper/paper-detail", { id });
}

/** 题目详情 */
export function quDetail(paperId: string, quId: string) {
  return client.post("/api/v1/exam/paper/qu-detail", { paperId, quId });
}

/** 保存答案 */
export function fillAnswer(body: {
  paperId: string;
  quId: string;
  answers?: string[];
  answer?: string;
}) {
  return client.post("/api/v1/exam/paper/fill-answer", body);
}

/** 交卷 */
export function handExam(paperId: string) {
  return client.post("/api/v1/exam/paper/hand-exam", { id: paperId });
}

/** 成绩/答卷结果 */
export function paperResult(id: string) {
  return client.get("/api/v1/exam/paper/paper-result", { id });
}
