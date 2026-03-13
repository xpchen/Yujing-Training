import React, { useState, useEffect } from "react";
import styles from "./index.module.scss";
import { exam } from "../../../api";
import { useParams, useNavigate } from "react-router-dom";
import { Spin, Button, Card } from "antd";

type QuItem = {
  quId: string;
  quType?: number;
  content?: string;
  score?: number;
  actualScore?: number;
  isRight?: boolean;
  answer?: string;
};

type ResultDetail = {
  id: string;
  title?: string;
  totalScore?: number;
  qualifyScore?: number;
  userScore?: number;
  objScore?: number;
  subjScore?: number;
  state?: number;
  quList?: QuItem[];
};

const ExamResultPage = () => {
  document.title = "成绩";
  const { paperId } = useParams<{ paperId: string }>();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [detail, setDetail] = useState<ResultDetail | null>(null);

  useEffect(() => {
    if (!paperId) return;
    setLoading(true);
    (exam.paperResult(paperId) as Promise<{ data: ResultDetail }>)
      .then((res) => setDetail(res.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, [paperId]);

  if (loading) {
    return (
      <div className="main-body">
        <div className={styles["content"]}>
          <div className="d-j-flex mt-50">
            <Spin size="large" />
          </div>
        </div>
      </div>
    );
  }

  if (!detail) {
    return (
      <div className="main-body">
        <div className={styles["content"]}>
          <p>无法加载成绩</p>
          <Button type="primary" onClick={() => navigate("/exam")}>
            返回考试列表
          </Button>
        </div>
      </div>
    );
  }

  const passed =
    detail.qualifyScore != null && detail.userScore != null && detail.userScore >= detail.qualifyScore;

  return (
    <div className="main-body">
      <div className={styles["content"]}>
        <div className={styles["header"]}>
          <h1 className={styles["title"]}>{detail.title} - 成绩</h1>
          <div className={styles["score-box"]}>
            <span className={styles["score"]}>{detail.userScore ?? 0}</span>
            <span className={styles["total"]}> / {detail.totalScore ?? 0} 分</span>
            {detail.qualifyScore != null && (
              <span className={passed ? styles["passed"] : styles["failed"]}>
                {passed ? " 及格" : " 未及格"}（及格分 {detail.qualifyScore}）
              </span>
            )}
          </div>
          {detail.objScore != null && detail.subjScore != null && (
            <div className={styles["meta"]}>
              客观题 {detail.objScore} 分，主观题 {detail.subjScore} 分
            </div>
          )}
        </div>

        {detail.quList && detail.quList.length > 0 && (
          <Card title="答题详情" className={styles["card"]} style={{ maxWidth: 800 }}>
            {detail.quList.map((q, i) => (
              <div key={q.quId || i} className={styles["qu-row"]}>
                <span className={styles["qu-index"]}>{i + 1}.</span>
                <span className={styles["qu-content"]}>{q.content || "题目"}</span>
                <span className={q.isRight ? styles["qu-right"] : styles["qu-wrong"]}>
                  {q.actualScore != null ? `${q.actualScore}/${q.score ?? 0} 分` : q.isRight ? "正确" : "错误"}
                </span>
              </div>
            ))}
          </Card>
        )}

        <div className={styles["actions"]}>
          <Button type="primary" onClick={() => navigate("/exam")}>
            返回考试列表
          </Button>
        </div>
      </div>
    </div>
  );
};

export default ExamResultPage;
