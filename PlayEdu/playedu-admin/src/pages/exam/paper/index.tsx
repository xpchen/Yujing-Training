import React, { useState, useEffect } from "react";
import {
  Input,
  Button,
  Space,
  Table,
  Modal,
  message,
  Select,
  Descriptions,
  Typography,
} from "antd";
import type { ColumnsType } from "antd/es/table";
import { ExclamationCircleFilled } from "@ant-design/icons";
import { exam } from "../../../api/index";
import { dateFormat } from "../../../utils/index";
import { PerButton } from "../../../compenents";

const { confirm } = Modal;
const { Text } = Typography;

interface DataType {
  id: string;
  userId?: number;
  examId?: string;
  title?: string;
  totalScore?: number;
  userScore?: number;
  qualifyScore?: number;
  userTime?: number;
  state?: number;
  realName?: string;
  createTime?: string;
  updateTime?: string;
}

const ExamPaperPage = () => {
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(1);
  const [size, setSize] = useState(10);
  const [list, setList] = useState<DataType[]>([]);
  const [total, setTotal] = useState(0);
  const [refresh, setRefresh] = useState(false);
  const [examId, setExamId] = useState<string>("");
  const [userId, setUserId] = useState<string>("");
  const [examOptions, setExamOptions] = useState<{ label: string; value: string }[]>([]);
  const [detailVisible, setDetailVisible] = useState(false);
  const [resultVisible, setResultVisible] = useState(false);
  const [currentId, setCurrentId] = useState("");
  const [detailData, setDetailData] = useState<any>(null);
  const [resultData, setResultData] = useState<any>(null);

  const columns: ColumnsType<DataType> = [
    { title: "考试", dataIndex: "title", key: "title", ellipsis: true, width: 180 },
    { title: "学员", dataIndex: "realName", key: "realName", width: 100 },
    {
      title: "总分",
      dataIndex: "totalScore",
      key: "totalScore",
      width: 70,
      render: (v: number) => v ?? "-",
    },
    {
      title: "得分",
      dataIndex: "userScore",
      key: "userScore",
      width: 70,
      render: (v: number) => v ?? "-",
    },
    {
      title: "及格分",
      dataIndex: "qualifyScore",
      key: "qualifyScore",
      width: 75,
      render: (v: number) => v ?? "-",
    },
    {
      title: "状态",
      dataIndex: "state",
      key: "state",
      width: 85,
      render: (v: number) => (v === 1 ? "未批阅" : "已批阅"),
    },
    {
      title: "答题时长(分)",
      dataIndex: "userTime",
      key: "userTime",
      width: 100,
      render: (v: number) => (v != null ? v : "-"),
    },
    {
      title: "交卷/更新时间",
      dataIndex: "updateTime",
      key: "updateTime",
      width: 165,
      render: (t: string, r: any) =>
        (r.updateTime || r.createTime) ? dateFormat(r.updateTime || r.createTime) : "-",
    },
    {
      title: "操作",
      key: "action",
      fixed: "right",
      width: 220,
      render: (_, record) => (
        <Space size="small">
          <PerButton
            type="link"
            text="详情"
            class="b-link c-red"
            icon={null}
            p="exam-paper"
            onClick={() => openDetail(record.id)}
            disabled={null}
          />
          <PerButton
            type="link"
            text="成绩"
            class="b-link c-red"
            icon={null}
            p="exam-paper"
            onClick={() => openResult(record.id)}
            disabled={null}
          />
          {record.state === 1 && (
            <PerButton
              type="link"
              text="批阅"
              class="b-link c-red"
              icon={null}
              p="exam-paper"
              onClick={() => handExam(record.id)}
              disabled={null}
            />
          )}
          <PerButton
            type="link"
            text="删除"
            class="b-link c-red"
            icon={null}
            p="exam-paper"
            onClick={() => delOne(record.id)}
            disabled={null}
          />
        </Space>
      ),
    },
  ];

  useEffect(() => {
    exam.examIndex(1, 500).then((res: any) => {
      const data = res.data?.data || [];
      setExamOptions(data.map((e: any) => ({ label: e.title || e.id, value: e.id })));
    });
  }, []);

  useEffect(() => {
    getData();
  }, [refresh, page, size]);

  const getData = () => {
    setLoading(true);
    exam
      .paperIndex(
        page,
        size,
        examId || undefined,
        userId ? parseInt(userId, 10) : undefined
      )
      .then((res: any) => {
        setList(res.data?.data || []);
        setTotal(res.data?.total || 0);
      })
      .finally(() => setLoading(false));
  };

  const openDetail = (id: string) => {
    setCurrentId(id);
    setDetailVisible(true);
    setDetailData(null);
    exam.paperDetailFull(id).then((res: any) => setDetailData(res.data || null));
  };

  const openResult = (id: string) => {
    setCurrentId(id);
    setResultVisible(true);
    setResultData(null);
    exam.paperResult(id).then((res: any) => setResultData(res.data || null));
  };

  const handExam = (id: string) => {
    confirm({
      title: "确认批阅",
      icon: <ExclamationCircleFilled />,
      content: "确认对该答卷进行批阅？",
      okText: "确认",
      cancelText: "取消",
      onOk() {
        exam.paperHandExam(id).then(() => {
          message.success("批阅成功");
          setRefresh(!refresh);
        });
      },
    });
  };

  const delOne = (id: string) => {
    confirm({
      title: "操作确认",
      icon: <ExclamationCircleFilled />,
      content: "确认删除该答卷记录？",
      okText: "确认",
      cancelText: "取消",
      onOk() {
        exam.paperDelete([id]).then(() => {
          message.success("操作成功");
          setRefresh(!refresh);
        });
      },
    });
  };

  const resetData = () => {
    setExamId("");
    setUserId("");
    setPage(1);
    setRefresh(!refresh);
  };

  return (
    <>
      <div className="playedu-main-top mb-24">
        <div className="d-flex j-b-flex">
          <div className="d-flex">
            <Select
              className="mr-16"
              style={{ width: 200 }}
              placeholder="选择考试"
              allowClear
              value={examId || undefined}
              onChange={setExamId}
              options={examOptions}
              showSearch
              optionFilterProp="label"
            />
            <Input
              className="mr-16"
              style={{ width: 120 }}
              placeholder="学员ID"
              value={userId}
              onChange={(e) => setUserId(e.target.value)}
              allowClear
            />
            <Button className="mr-16" onClick={resetData}>
              重置
            </Button>
            <Button type="primary" onClick={() => setPage(1) || setRefresh(!refresh)}>
              查询
            </Button>
          </div>
        </div>
      </div>
      <div className="float-left">
        <Table
          columns={columns}
          dataSource={list}
          loading={loading}
          rowKey="id"
          pagination={{
            current: page,
            pageSize: size,
            total,
            showSizeChanger: true,
            onChange: (p, s) => {
              setPage(p);
              setSize(s || 10);
            },
          }}
        />
      </div>

      <Modal
        title="答卷详情"
        open={detailVisible}
        onCancel={() => setDetailVisible(false)}
        footer={null}
        width={640}
      >
        {detailData ? (
          <>
            <Descriptions column={1} size="small">
              <Descriptions.Item label="考试">{detailData.title}</Descriptions.Item>
              <Descriptions.Item label="总分">{detailData.totalScore}</Descriptions.Item>
              <Descriptions.Item label="得分">{detailData.userScore ?? "-"}</Descriptions.Item>
              <Descriptions.Item label="及格分">{detailData.qualifyScore}</Descriptions.Item>
              <Descriptions.Item label="答题时长(分钟)">{detailData.userTime ?? "-"}</Descriptions.Item>
              <Descriptions.Item label="状态">{detailData.state === 1 ? "未批阅" : "已批阅"}</Descriptions.Item>
            </Descriptions>
            {detailData.radioList?.length > 0 && (
              <div className="mt-16">
                <Text strong>单选题（{detailData.radioList.length} 题）</Text>
              </div>
            )}
            {detailData.multiList?.length > 0 && (
              <div className="mt-8">
                <Text strong>多选题（{detailData.multiList.length} 题）</Text>
              </div>
            )}
          </>
        ) : (
          <div className="text-center">加载中...</div>
        )}
      </Modal>

      <Modal
        title="答卷成绩"
        open={resultVisible}
        onCancel={() => setResultVisible(false)}
        footer={null}
        width={720}
      >
        {resultData ? (
          <>
            <Descriptions column={2} size="small" className="mb-16">
              <Descriptions.Item label="考试">{resultData.title}</Descriptions.Item>
              <Descriptions.Item label="总分">{resultData.totalScore}</Descriptions.Item>
              <Descriptions.Item label="得分">{resultData.userScore ?? "-"}</Descriptions.Item>
              <Descriptions.Item label="及格分">{resultData.qualifyScore}</Descriptions.Item>
            </Descriptions>
            {resultData.quList?.length > 0 ? (
              <div style={{ maxHeight: 400, overflow: "auto" }}>
                {resultData.quList.map((q: any, idx: number) => (
                  <div key={q.quId || idx} className="mb-16 pb-16" style={{ borderBottom: "1px solid #f0f0f0" }}>
                    <Text strong>
                      {idx + 1}. [{q.quType === 1 ? "单选" : q.quType === 2 ? "多选" : q.quType === 3 ? "判断" : "简答"}]
                      {q.content && (q.content.length > 80 ? q.content.slice(0, 80) + "..." : q.content)}
                    </Text>
                    <div className="mt-8">
                      <Text type="secondary">用户答案：{q.answer ?? "-"}</Text>
                    </div>
                    <div className="mt-4">
                      <Text type="secondary">得分：{q.actualScore ?? 0} / {q.score ?? 0}</Text>
                      {q.isRight != null && (
                        <Text type={q.isRight ? "success" : "danger"} className="ml-8">
                          {q.isRight ? "正确" : "错误"}
                        </Text>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <Text type="secondary">暂无题目明细</Text>
            )}
          </>
        ) : (
          <div className="text-center">加载中...</div>
        )}
      </Modal>
    </>
  );
};

export default ExamPaperPage;
