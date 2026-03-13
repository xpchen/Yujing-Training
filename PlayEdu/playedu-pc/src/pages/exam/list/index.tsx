import React, { useState, useEffect } from "react";
import styles from "./index.module.scss";
import { exam } from "../../../api";
import { Row, Col, Spin, Card, Button, Empty } from "antd";
import { useNavigate } from "react-router-dom";

type ExamItem = {
  id: string;
  title: string;
  content?: string;
  totalScore?: number;
  qualifyScore?: number;
  totalTime?: number;
  timeLimit?: boolean;
  startTime?: string;
  endTime?: string;
};

type PaperItem = {
  id: string;
  examId: string;
  state: number; // 0=考试中 1=待阅卷 2=已完成
};

const ExamListPage = () => {
  document.title = "考试列表";
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [exams, setExams] = useState<ExamItem[]>([]);
  const [papersByExamId, setPapersByExamId] = useState<Record<string, PaperItem>>({});

  useEffect(() => {
    load();
  }, []);

  const load = () => {
    setLoading(true);
    Promise.all([
      exam.listExams() as Promise<{ data: ExamItem[] }>,
      exam.paperIndex({ page: 1, size: 200 }) as Promise<{ data: { data: PaperItem[] } }>,
    ])
      .then(([examRes, paperRes]) => {
        setExams(examRes.data || []);
        const map: Record<string, PaperItem> = {};
        (paperRes.data?.data || []).forEach((p: PaperItem) => {
          if (p.examId && (!map[p.examId] || p.state === 0)) map[p.examId] = p;
        });
        setPapersByExamId(map);
      })
      .catch(() => {})
      .finally(() => setLoading(false));
  };

  const handleStart = (examId: string) => {
    const paper = papersByExamId[examId];
    if (paper) {
      if (paper.state === 0) navigate(`/exam/paper/${paper.id}`);
      else if (paper.state === 1 || paper.state === 2) navigate(`/exam/result/${paper.id}`);
      return;
    }
    (exam.createPaper(examId) as Promise<{ data: { id: string } }>)
      .then((res) => navigate(`/exam/paper/${res.data.id}`))
      .catch(() => {});
  };

  const formatTime = (t?: string) => (t ? new Date(t).toLocaleString("zh-CN") : "");

  return (
    <div className="main-body">
      <div className={styles["content"]}>
        {loading && (
          <Row style={{ width: 1200 }}>
            <div className="float-left d-j-flex mt-50">
              <Spin size="large" />
            </div>
          </Row>
        )}
        {!loading && exams.length === 0 && (
          <Row style={{ width: 1200 }}>
            <Col span={24}>
              <Empty description="暂无可参加的考试" />
            </Col>
          </Row>
        )}
        {!loading && exams.length > 0 && (
          <Row gutter={[24, 24]} style={{ width: 1200 }}>
            {exams.map((item) => {
              const paper = papersByExamId[item.id];
              const stateLabel =
                paper?.state === 0 ? "继续考试" : paper?.state === 1 ? "待阅卷" : paper?.state === 2 ? "查看成绩" : "去考试";
              const isStart = !paper || paper.state === 0;
              return (
                <Col span={24} key={item.id}>
                  <Card className={styles["card"]} bordered={false}>
                    <div className={styles["top"]}>
                      <span className={styles["title"]}>{item.title}</span>
                      <span className={styles["meta"]}>
                        总分 {item.totalScore ?? 0} 分 · 及格 {item.qualifyScore ?? 0} 分
                        {item.totalTime != null && ` · ${item.totalTime} 分钟`}
                      </span>
                    </div>
                    {item.timeLimit && (item.startTime || item.endTime) && (
                      <div className={styles["time"]}>
                        时间：{formatTime(item.startTime)} 至 {formatTime(item.endTime)}
                      </div>
                    )}
                    {item.content && <div className={styles["desc"]}>{item.content}</div>}
                    <div className={styles["actions"]}>
                      <Button type="primary" onClick={() => handleStart(item.id)}>
                        {isStart ? (paper ? "继续考试" : "去考试") : stateLabel}
                      </Button>
                      {paper && (paper.state === 1 || paper.state === 2) && (
                        <Button className="ml-8" onClick={() => navigate(`/exam/result/${paper.id}`)}>
                          查看成绩
                        </Button>
                      )}
                    </div>
                  </Card>
                </Col>
              );
            })}
          </Row>
        )}
      </div>
    </div>
  );
};

export default ExamListPage;
