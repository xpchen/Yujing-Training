import React, { useState, useEffect } from "react";
import { Input, Button, Space, Table, Modal, message } from "antd";
import type { ColumnsType } from "antd/es/table";
import { PlusOutlined, ExclamationCircleFilled } from "@ant-design/icons";
import { exam } from "../../../api/index";
import { PerButton } from "../../../compenents";
import { PaperRuleCreate } from "./compenents/create";
import { PaperRuleUpdate } from "./compenents/update";

const { confirm } = Modal;

interface DataType {
  id: string;
  title?: string;
  total_score?: number;
  total_time?: number;
  qualify_score?: number;
  state?: number;
}

const ExamPaperRulePage = () => {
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

  const columns: ColumnsType<DataType> = [
    { title: "标题", dataIndex: "title", key: "title", ellipsis: true },
    {
      title: "总分",
      dataIndex: "total_score",
      key: "total_score",
      width: 80,
      render: (v: number, r: any) => v ?? r.totalScore ?? "-",
    },
    {
      title: "时长(分)",
      dataIndex: "total_time",
      key: "total_time",
      width: 90,
      render: (v: number, r: any) => v ?? r.totalTime ?? "-",
    },
    {
      title: "及格分",
      dataIndex: "qualify_score",
      key: "qualify_score",
      width: 80,
      render: (v: number, r: any) => v ?? r.qualifyScore ?? "-",
    },
    {
      title: "状态",
      dataIndex: "state",
      key: "state",
      width: 80,
      render: (v: number) => (v === 1 ? "启用" : "关闭"),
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
            p="exam-paper-rule-cud"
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
            p="exam-paper-rule-cud"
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
      .paperRuleIndex(page, size, title || undefined)
      .then((res: any) => {
        setList(res.data?.data || []);
        setTotal(res.data?.total || 0);
      })
      .finally(() => setLoading(false));
  };

  const resetData = () => {
    setTitle("");
    setPage(1);
    setRefresh(!refresh);
  };

  const delOne = (id: string) => {
    confirm({
      title: "操作确认",
      icon: <ExclamationCircleFilled />,
      content: "确认删除该组卷规则？",
      centered: true,
      okText: "确认",
      cancelText: "取消",
      onOk() {
        exam.paperRuleDelete([id]).then(() => {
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
              text="新建组卷规则"
              class="mr-16"
              icon={<PlusOutlined />}
              p="exam-paper-rule-cud"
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
        <PaperRuleCreate
          open={createVisible}
          onCancel={() => {
            setCreateVisible(false);
            setRefresh(!refresh);
          }}
        />
        <PaperRuleUpdate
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

export default ExamPaperRulePage;
