import React, { useState, useEffect } from "react";
import { Input, Button, Space, Table, Modal, message, Select } from "antd";
import type { ColumnsType } from "antd/es/table";
import { PlusOutlined, ExclamationCircleFilled } from "@ant-design/icons";
import { exam } from "../../api/index";
import { dateFormat } from "../../utils/index";
import { PerButton } from "../../compenents";
import { ExamCreate } from "./compenents/create";
import { ExamUpdate } from "./compenents/update";

const { confirm } = Modal;

interface DataType {
  id: string;
  title: string;
  state?: number;
  ruleId?: string;
  timeLimit?: boolean;
  startTime?: string;
  endTime?: string;
  examUser?: number;
  unreadPaper?: number;
}

const ExamPage = () => {
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(1);
  const [size, setSize] = useState(10);
  const [list, setList] = useState<DataType[]>([]);
  const [total, setTotal] = useState(0);
  const [refresh, setRefresh] = useState(false);
  const [createVisible, setCreateVisible] = useState(false);
  const [updateVisible, setUpdateVisible] = useState(false);
  const [editId, setEditId] = useState("");
  const [title, setTitle] = useState("");
  const [state, setState] = useState<number | undefined>(undefined);

  const columns: ColumnsType<DataType> = [
    { title: "标题", dataIndex: "title", key: "title", ellipsis: true },
    {
      title: "状态",
      dataIndex: "state",
      key: "state",
      width: 80,
      render: (v: number) => (v === 1 ? "开启" : "关闭"),
    },
    {
      title: "时间限制",
      dataIndex: "timeLimit",
      key: "timeLimit",
      width: 90,
      render: (v: boolean) => (v ? "是" : "否"),
    },
    {
      title: "开始时间",
      dataIndex: "startTime",
      key: "startTime",
      width: 160,
      render: (t: string) => (t ? dateFormat(t) : "-"),
    },
    {
      title: "结束时间",
      dataIndex: "endTime",
      key: "endTime",
      width: 160,
      render: (t: string) => (t ? dateFormat(t) : "-"),
    },
    {
      title: "参考人数",
      dataIndex: "examUser",
      key: "examUser",
      width: 90,
      render: (v: number) => v ?? 0,
    },
    {
      title: "未批阅",
      dataIndex: "unreadPaper",
      key: "unreadPaper",
      width: 80,
      render: (v: number) => v ?? 0,
    },
    {
      title: "操作",
      key: "action",
      fixed: "right",
      width: 140,
      render: (_, record) => (
        <Space size="small">
          <PerButton
            type="link"
            text="编辑"
            class="b-link c-red"
            icon={null}
            p="exam-cud"
            onClick={() => {
              setEditId(record.id);
              setUpdateVisible(true);
            }}
            disabled={null}
          />
          <PerButton
            type="link"
            text="删除"
            class="b-link c-red"
            icon={null}
            p="exam-cud"
            onClick={() => delOne(record.id)}
            disabled={null}
          />
        </Space>
      ),
    },
  ];

  useEffect(() => {
    getData();
  }, [refresh, page, size]);

  const getData = () => {
    setLoading(true);
    exam
      .examIndex(page, size, title || undefined, state)
      .then((res: any) => {
        setList(res.data?.data || []);
        setTotal(res.data?.total || 0);
      })
      .finally(() => setLoading(false));
  };

  const resetData = () => {
    setTitle("");
    setState(undefined);
    setPage(1);
    setRefresh(!refresh);
  };

  const delOne = (id: string) => {
    confirm({
      title: "操作确认",
      icon: <ExclamationCircleFilled />,
      content: "确认删除该考试？",
      centered: true,
      okText: "确认",
      cancelText: "取消",
      onOk() {
        exam.examDelete([id]).then(() => {
          message.success("操作成功");
          setRefresh(!refresh);
        });
      },
    });
  };

  return (
    <>
      <div className="playedu-main-top mb-24">
        <div className="d-flex j-b-flex">
          <div className="d-flex">
            <PerButton
              type="primary"
              text="新建考试"
              class="mr-16"
              icon={<PlusOutlined />}
              p="exam-cud"
              onClick={() => setCreateVisible(true)}
              disabled={null}
            />
            <Input
              className="mr-16"
              style={{ width: 160 }}
              placeholder="标题"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              allowClear
            />
            <Select
              className="mr-16"
              style={{ width: 100 }}
              placeholder="状态"
              allowClear
              value={state}
              onChange={setState}
              options={[
                { label: "开启", value: 1 },
                { label: "关闭", value: 0 },
              ]}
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
      <ExamCreate
        open={createVisible}
        onCancel={() => {
          setCreateVisible(false);
          setRefresh(!refresh);
        }}
      />
      <ExamUpdate
        id={editId}
        open={updateVisible}
        onCancel={() => {
          setUpdateVisible(false);
          setEditId("");
          setRefresh(!refresh);
        }}
      />
    </>
  );
};

export default ExamPage;
