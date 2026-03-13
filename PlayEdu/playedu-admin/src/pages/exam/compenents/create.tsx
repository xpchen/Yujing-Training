import React, { useState, useEffect } from "react";
import { Modal, Form, Input, Select, Switch, message, Spin } from "antd";
import { exam } from "../../../api/index";

interface PropInterface {
  open: boolean;
  onCancel: () => void;
}

export const ExamCreate: React.FC<PropInterface> = ({ open, onCancel }) => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [ruleOptions, setRuleOptions] = useState<{ label: string; value: string }[]>([]);

  useEffect(() => {
    if (open) {
      form.resetFields();
      exam.paperRuleList().then((res: any) => {
        const list = res.data || [];
        setRuleOptions(list.map((r: any) => ({ label: r.title || r.id, value: r.id })));
      });
    }
  }, [open]);

  const onFinish = (values: any) => {
    if (loading) return;
    setLoading(true);
    const body = {
      title: values.title,
      content: values.content || "",
      open: values.open !== false,
      password: values.password || "",
      state: values.state !== undefined ? values.state : 0,
      ruleId: values.rule_id || "",
      timeLimit: values.time_limit === true,
      startTime: values.start_time || null,
      endTime: values.end_time || null,
    };
    exam
      .examSave(body)
      .then(() => {
        message.success("保存成功");
        onCancel();
      })
      .finally(() => setLoading(false));
  };

  return (
    <Modal
      title="新建考试"
      open={open}
      onCancel={onCancel}
      onOk={() => form.submit()}
      okButtonProps={{ loading }}
      width={560}
      destroyOnClose
    >
      <Form
        form={form}
        layout="vertical"
        initialValues={{ open: true, state: 0, time_limit: false }}
        onFinish={onFinish}
      >
        <Form.Item name="title" label="标题" rules={[{ required: true, message: "请输入标题" }]}>
          <Input placeholder="请输入考试标题" />
        </Form.Item>
        <Form.Item name="content" label="说明">
          <Input.TextArea rows={2} placeholder="选填" />
        </Form.Item>
        <Form.Item name="rule_id" label="组卷规则" rules={[{ required: true, message: "请选择组卷规则" }]}>
          <Select
            placeholder="请选择组卷规则"
            allowClear
            options={ruleOptions}
            showSearch
            optionFilterProp="label"
          />
        </Form.Item>
        <Form.Item name="open" label="开放报名" valuePropName="checked">
          <Switch />
        </Form.Item>
        <Form.Item name="password" label="考试密码">
          <Input.Password placeholder="选填，不填则无需密码" />
        </Form.Item>
        <Form.Item name="state" label="状态" initialValue={0}>
          <Select
            options={[
              { label: "关闭", value: 0 },
              { label: "开启", value: 1 },
            ]}
          />
        </Form.Item>
        <Form.Item name="time_limit" label="时间限制" valuePropName="checked">
          <Switch />
        </Form.Item>
        <Form.Item noStyle shouldUpdate={(_, v) => v.time_limit}>
          {({ getFieldValue }) =>
            getFieldValue("time_limit") ? (
              <>
                <Form.Item name="start_time" label="开始时间">
                  <Input type="datetime-local" />
                </Form.Item>
                <Form.Item name="end_time" label="结束时间">
                  <Input type="datetime-local" />
                </Form.Item>
              </>
            ) : null
          }
        </Form.Item>
      </Form>
    </Modal>
  );
};
