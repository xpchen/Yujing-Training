import React, { useState, useEffect, useCallback, useRef } from "react";
import styles from "./index.module.scss";
import { exam } from "../../../api";
import { useParams, useNavigate } from "react-router-dom";
import { Spin, Button, Radio, Checkbox, Input, Modal } from "antd";
import { ExclamationCircleFilled } from "@ant-design/icons";

const QuType = { RADIO: 1, MULTI: 2, JUDGE: 3, SAQ: 4 };
const { confirm } = Modal;
const { TextArea } = Input;

type PaperQu = {
  id: string;
  paperId: string;
  quId: string;
  quType: number;
  answered?: boolean;
  answer?: string;
  sort?: number;
  score?: number;
  content?: string;
};

type QuDetail = {
  quId: string;
  content?: string;
  answerList?: { id: string; content?: string; checked?: boolean; abc?: string }[];
};

type PaperDetail = {
  id: string;
  title?: string;
  totalTime?: number;
  createTime?: string;
  state?: number;
  quList?: PaperQu[];
};

const ExamPaperPage = () => {
  document.title = "答题";
  const { paperId } = useParams<{ paperId: string }>();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [detail, setDetail] = useState<PaperDetail | null>(null);
  const [quDetails, setQuDetails] = useState<Record<string, QuDetail>>({});
  const [currentIndex, setCurrentIndex] = useState(0);
  const [submitting, setSubmitting] = useState(false);
  const [localAnswers, setLocalAnswers] = useState<Record<string, string[]>>({});
  const [localAnswerText, setLocalAnswerText] = useState<Record<string, string>>({});
  const [remainingSeconds, setRemainingSeconds] = useState<number | null>(null);
  const autoSubmittedRef = useRef(false);

  const load = useCallback(() => {
    if (!paperId) return;
    setLoading(true);
    (exam.paperDetail(paperId) as Promise<{ data: PaperDetail }>)
      .then((res) => {
        const d = res.data;
        if (!d || d.state !== 0) {
          if (d?.id) navigate(`/exam/result/${d.id}`);
          return;
        }
        setDetail(d);
        if (d.totalTime != null && d.totalTime > 0) {
          const createMs = d.createTime ? new Date(d.createTime).getTime() : Date.now();
          const endMs = createMs + d.totalTime * 60 * 1000;
          const remain = Math.max(0, Math.floor((endMs - Date.now()) / 1000));
          setRemainingSeconds(remain);
        } else {
          setRemainingSeconds(null);
        }
        const list = d.quList || [];
        return Promise.all(
          list.map((q) =>
            (exam.quDetail(paperId, q.quId) as Promise<{ data: QuDetail }>).then((r) => ({ quId: q.quId, data: r.data }))
          )
        ).then((arr) => {
          const map: Record<string, QuDetail> = {};
          arr.forEach(({ quId, data }) => (map[quId] = data));
          setQuDetails(map);
        });
      })
      .catch(() => {})
      .finally(() => setLoading(false));
  }, [paperId, navigate]);

  useEffect(() => {
    load();
  }, [load]);

  useEffect(() => {
    if (remainingSeconds === null) return;
    if (remainingSeconds <= 0) {
      if (!autoSubmittedRef.current && paperId) {
        autoSubmittedRef.current = true;
        (exam.handExam(paperId) as Promise<unknown>).then(() => navigate(`/exam/result/${paperId}`));
      }
      return;
    }
    const tid = setInterval(() => {
      setRemainingSeconds((prev) => (prev == null || prev <= 0 ? 0 : prev - 1));
    }, 1000);
    return () => clearInterval(tid);
  }, [remainingSeconds, paperId, navigate]);

  const saveAnswer = (quId: string, answers: string[]) => {
    setLocalAnswers((prev) => ({ ...prev, [quId]: answers }));
    if (!paperId) return;
    exam.fillAnswer({ paperId, quId, answers }).catch(() => {});
  };

  const saveAnswerText = (quId: string, answer: string) => {
    setLocalAnswerText((prev) => ({ ...prev, [quId]: answer }));
    if (!paperId) return;
    exam.fillAnswer({ paperId, quId, answer }).catch(() => {});
  };

  const getOptionValue = (quId: string, options: { id: string; checked?: boolean }[]) => {
    if (localAnswers[quId] !== undefined) return localAnswers[quId];
    return options.filter((o) => o.checked).map((o) => o.id);
  };

  const handleHandExam = () => {
    if (!paperId) return;
    confirm({
      title: "确认交卷？",
      icon: <ExclamationCircleFilled />,
      content: "交卷后将无法继续答题。",
      okText: "交卷",
      cancelText: "取消",
      onOk() {
        setSubmitting(true);
        (exam.handExam(paperId) as Promise<unknown>)
          .then(() => navigate(`/exam/result/${paperId}`))
          .finally(() => setSubmitting(false));
      },
    });
  };

  if (loading || !detail) {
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

  const quList = detail.quList || [];
  const current = quList[currentIndex];
  const quDetail = current ? quDetails[current.quId] : null;
  const options = quDetail?.answerList || [];

  return (
    <div className="main-body">
      <div className={styles["content"]}>
        <div className={styles["header"]}>
          <div className={styles["header-row"]}>
            <h1 className={styles["title"]}>{detail.title}</h1>
            {remainingSeconds != null && (
              <span className={remainingSeconds <= 60 ? styles["countdown-warn"] : styles["countdown"]}>
                剩余 {Math.floor(remainingSeconds / 60)} 分 {remainingSeconds % 60} 秒
              </span>
            )}
          </div>
          {detail.totalTime != null && (
            <span className={styles["meta"]}>考试时长：{detail.totalTime} 分钟</span>
          )}
        </div>

        <div className={styles["body"]}>
          <div className={styles["sidebar"]}>
            <div className={styles["nav-title"]}>题号</div>
            <div className={styles["nav-list"]}>
              {quList.map((q, i) => (
                <div
                  key={q.id}
                  className={
                    i === currentIndex ? styles["nav-item-active"] : styles["nav-item"]
                  }
                  onClick={() => setCurrentIndex(i)}
                >
                  {i + 1}
                </div>
              ))}
            </div>
          </div>
          <div className={styles["main"]}>
            {current && (
              <>
                <div className={styles["qu-header"]}>
                  第 {currentIndex + 1} 题
                  {(current.quType === QuType.RADIO || current.quType === QuType.JUDGE) && "（单选题）"}
                  {current.quType === QuType.MULTI && "（多选题）"}
                  {current.quType === QuType.SAQ && "（简答题）"}
                  {current.score != null && `（${current.score} 分）`}
                </div>
                <div className={styles["qu-content"]}>{current.content || quDetail?.content}</div>
                <div className={styles["qu-options"]}>
                  {(current.quType === QuType.RADIO || current.quType === QuType.JUDGE) && (
                    <Radio.Group
                      value={(getOptionValue(current.quId, options)[0] as string) || undefined}
                      onChange={(e) => saveAnswer(current.quId, [e.target.value])}
                    >
                      {options.map((o) => (
                        <Radio key={o.id} value={o.id} className={styles["option"]}>
                          {o.abc != null && `${o.abc}. `}
                          {o.content}
                        </Radio>
                      ))}
                    </Radio.Group>
                  )}
                  {current.quType === QuType.MULTI && (
                    <Checkbox.Group
                      value={getOptionValue(current.quId, options)}
                      onChange={(vals: string[]) => saveAnswer(current.quId, vals)}
                    >
                      {options.map((o) => (
                        <Checkbox key={o.id} value={o.id} className={styles["option"]}>
                          {o.abc != null && `${o.abc}. `}
                          {o.content}
                        </Checkbox>
                      ))}
                    </Checkbox.Group>
                  )}
                  {current.quType === QuType.SAQ && (
                    <TextArea
                      rows={4}
                      placeholder="请输入答案"
                      value={localAnswerText[current.quId] ?? current.answer ?? ""}
                      onChange={(e) => setLocalAnswerText((prev) => ({ ...prev, [current.quId]: e.target.value }))}
                      onBlur={(e) => saveAnswerText(current.quId, e.target.value)}
                    />
                  )}
                </div>
                <div className={styles["footer-actions"]}>
                  <Button disabled={currentIndex === 0} onClick={() => setCurrentIndex((i) => i - 1)}>
                    上一题
                  </Button>
                  <Button
                    type="primary"
                    onClick={() =>
                      currentIndex < quList.length - 1 ? setCurrentIndex((i) => i + 1) : handleHandExam()
                    }
                  >
                    {currentIndex < quList.length - 1 ? "下一题" : "交卷"}
                  </Button>
                  <Button type="primary" loading={submitting} onClick={handleHandExam} className="ml-8">
                    交卷
                  </Button>
                </div>
              </>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default ExamPaperPage;
