import React, { useState, useEffect } from "react";
import { Input, Button, Space, Table, Modal, message, Select } from "antd";
import type { ColumnsType } from "antd/es/table";
import { PlusOutlined, ExclamationCircleFilled } from "@ant-design/icons";
import { exam } from "../../../api/index";
import { dateFormat } from "../../../utils/index";
import { PerButton } from "../../../compenents";
import { QuCreate } from "./compenents/create";
import { QuUpdate } from "./compenents/update";

const { confirm } = Modal;

const QU_TYPE_MAP: Record<number, string> = {
  1: "单选",
  2: "多选",
  3: "判断",
  4: "简答",
};

interface DataType {
  id: string;
  qu_type?: number;
  content?: string;
  create_time?: string;
}

const ExamQuPage = () => {
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(1);
  const [size, setSize] = useState(10);
  const [list, setList] = useState<DataType[]>([]);
  const [total, setTotal] = useState(0);
  const [refresh, setRefresh] = useState(false);
  const [createVisible, setCreateVisible] = useState(false);
  const [updateVisible, setUpdateVisible] = useState(false);
  const [editId, setEditId] = useState("");
  const [content, setContent] = useState("");
  const [quType, setQuType] = useState<number | undefined>(undefined);
  const [repoIds, setRepoIds] = useState<string>("");

  const columns: ColumnsType<DataType> = [
    {
      title: "题型",
      dataIndex: "qu_type",
      key: "qu_type",
      width: 80,
      render: (v: number, r: any) => QU_TYPE_MAP[v ?? r.quType] ?? "-",
    },
    {
      title: "题干",
      dataIndex: "content",
      key: "content",
      ellipsis: true,
      render: (t: string) => (t && t.length > 50 ? t.slice(0, 50) + "..." : t || "-"),
    },
    {
      title: "创建时间",
      dataIndex: "create_time",
      key: "create_time",
      width: 160,
      render: (t: string, r: any) => (r.create_time || r.createTime ? dateFormat(r.create_time || r.createTime) : "-"),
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
            p="exam-qu-cud"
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
            p="exam-qu-cud"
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
      .quIndex(page, size, quType, content || undefined, repoIds || undefined)
      .then((res: any) => {
        setList(res.data?.data || []);
        setTotal(res.data?.total || 0);
      })
      .finally(() => setLoading(false));
  };

  const resetData = () => {
    setContent("");
    setQuType(undefined);
    setRepoIds("");
    setPage(1);
    setRefresh(!refresh);
  };

  const delOne = (id: string) => {
    confirm({
      title: "操作确认",
      icon: <ExclamationCircleFilled />,
      content: "确认删除该题目？",
      centered: true,
      okText: "确认",
      cancelText: "取消",
      onOk() {
        exam.quDelete([id]).then(() => {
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
              text="新建题目"
              class="mr-16"
              icon={<PlusOutlined />}
              p="exam-qu-cud"
              onClick={() => setCreateVisible(true)}
              disabled={null}
            />
            <Select
              className="mr-16"
              style={{ width: 100 }}
              placeholder="题型"
              allowClear
              value={quType}
              onChange={setQuType}
              options={[
                { label: "单选", value: 1 },
                { label: "多选", value: 2 },
                { label: "判断", value: 3 },
                { label: "简答", value: 4 },
              ]}
            />
            <Input
              className="mr-16"
              style={{ width: 160 }}
              placeholder="题干关键词"
              value={content}
              onChange={(e) => setContent(e.target.value)}
              allowClear
            />
            <Input
              className="mr-16"
              style={{ width: 140 }}
              placeholder="题库ID(逗号分隔)"
              value={repoIds}
              onChange={(e) => setRepoIds(e.target.value)}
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
        <QuCreate
          open={createVisible}
          onCancel={() => {
            setCreateVisible(false);
            setRefresh(!refresh);
          }}
        />
        <QuUpdate
          id={editId}
          open={updateVisible}
          onCancel={() => {
            setUpdateVisible(false);
            setEditId("");
            setRefresh(!refresh);
          }}
        />
      </div>
    </>
  );
};

export default ExamQuPage;
