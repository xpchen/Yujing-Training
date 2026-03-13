import React, { useState, useEffect } from "react";
import { Modal, Form, Input, Select, InputNumber, Button, message, Space, Spin } from "antd";
import { PlusOutlined, MinusCircleOutlined } from "@ant-design/icons";
import { exam } from "../../../../api/index";

interface PropInterface {
  id: string;
  open: boolean;
  onCancel: () => void;
}

export const PaperRuleUpdate: React.FC<PropInterface> = ({ id, open, onCancel }) => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [init, setInit] = useState(true);
  const [repoOptions, setRepoOptions] = useState<{ label: string; value: string }[]>([]);

  useEffect(() => {
    if (open) {
      exam.quRepoList().then((res: any) => {
        const list = res.data || [];
        setRepoOptions(list.map((r: any) => ({ label: (r.title || r.code) || r.id, value: r.id })));
      });
    }
  }, [open]);

  useEffect(() => {
    if (open && id) {
      setInit(true);
      exam
        .paperRuleDetail(id)
        .then((res: any) => {
          const d = res.data || {};
          const repoList = d.repoList || [];
          if (repoList.length === 0) repoList.push({});
          form.setFieldsValue({
            title: d.title,
            totalScore: d.totalScore ?? 100,
            totalTime: d.totalTime ?? 60,
            qualifyScore: d.qualifyScore ?? 60,
            code: d.code || "",
            remark: d.remark || "",
            state: d.state ?? 0,
            repoList,
          });
        })
        .finally(() => setInit(false));
    }
  }, [open, id]);

  const onFinish = (values: any) => {
    if (loading) return;
    setLoading(true);
    const repoList = (values.repoList || []).filter((r: any) => r.repoId).map((r: any) => ({
      id: r.id,
      ruleId: id,
      repoId: r.repoId,
      radioCount: r.radioCount ?? 0,
      radioScore: r.radioScore ?? 0,
      multiCount: r.multiCount ?? 0,
      multiScore: r.multiScore ?? 0,
      judgeCount: r.judgeCount ?? 0,
      judgeScore: r.judgeScore ?? 0,
      saqCount: r.saqCount ?? 0,
      saqScore: r.saqScore ?? 0,
    }));
    const body = {
      id,
      title: values.title,
      totalScore: values.totalScore ?? 0,
      totalTime: values.totalTime ?? 60,
      qualifyScore: values.qualifyScore ?? 60,
      remark: values.remark || "",
      code: values.code || "",
      state: values.state ?? 0,
      repoList,
    };
    exam
      .paperRuleSave(body)
      .then(() => {
        message.success("保存成功");
        onCancel();
      })
      .finally(() => setLoading(false));
  };

  return (
    <Modal
      title="编辑组卷规则"
      open={open}
      onCancel={onCancel}
      onOk={() => form.submit()}
      okButtonProps={{ loading }}
      width={720}
      destroyOnClose
    >
      {init ? (
        <div className="text-center mt-30">
          <Spin />
        </div>
      ) : (
        <Form form={form} layout="vertical" onFinish={onFinish}>
          <Form.Item name="title" label="标题" rules={[{ required: true, message: "请输入标题" }]}>
            <Input placeholder="请输入规则标题" />
          </Form.Item>
          <Form.Item name="totalScore" label="总分">
            <InputNumber min={0} style={{ width: 120 }} />
          </Form.Item>
          <Form.Item name="totalTime" label="考试时长(分钟)">
            <InputNumber min={0} style={{ width: 120 }} />
          </Form.Item>
          <Form.Item name="qualifyScore" label="及格分">
            <InputNumber min={0} style={{ width: 120 }} />
          </Form.Item>
          <Form.Item name="code" label="编码">
            <Input placeholder="选填" style={{ width: 200 }} />
          </Form.Item>
          <Form.Item name="remark" label="备注">
            <Input.TextArea rows={2} placeholder="选填" />
          </Form.Item>
          <Form.Item name="state" label="状态">
            <Select
              style={{ width: 100 }}
              options={[
                { label: "关闭", value: 0 },
                { label: "启用", value: 1 },
              ]}
            />
          </Form.Item>
          <Form.Item label="关联题库">
            <Form.List name="repoList">
              {(fields, { add, remove }) => (
                <>
                  {fields.map(({ key, name, ...rest }) => (
                    <Space key={key} align="baseline" style={{ marginBottom: 8 }}>
                      <Form.Item {...rest} name={[name, "repoId"]}>
                        <Select
                          placeholder="选择题库"
                          style={{ width: 160 }}
                          allowClear
                          options={repoOptions}
                          showSearch
                          optionFilterProp="label"
                        />
                      </Form.Item>
                      <Form.Item {...rest} name={[name, "radioCount"]} label="单选数">
                        <InputNumber min={0} style={{ width: 64 }} />
                      </Form.Item>
                      <Form.Item {...rest} name={[name, "radioScore"]} label="单选分">
                        <InputNumber min={0} style={{ width: 64 }} />
                      </Form.Item>
                      <Form.Item {...rest} name={[name, "multiCount"]} label="多选数">
                        <InputNumber min={0} style={{ width: 64 }} />
                      </Form.Item>
                      <Form.Item {...rest} name={[name, "multiScore"]} label="多选分">
                        <InputNumber min={0} style={{ width: 64 }} />
                      </Form.Item>
                      <MinusCircleOutlined onClick={() => remove(name)} />
                    </Space>
                  ))}
                  <Form.Item>
                    <Button type="dashed" onClick={() => add()} icon={<PlusOutlined />}>
                      添加题库
                    </Button>
                  </Form.Item>
                </>
              )}
            </Form.List>
          </Form.Item>
        </Form>
      )}
    </Modal>
  );
};
