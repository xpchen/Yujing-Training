import React, { useEffect } from "react";
import { Modal, Form, Input, message } from "antd";
import { exam } from "../../../../api/index";

interface PropInterface {
  open: boolean;
  onCancel: () => void;
}

export const QuRepoCreate: React.FC<PropInterface> = ({ open, onCancel }) => {
  const [form] = Form.useForm();
  const [loading, setLoading] = React.useState(false);

  useEffect(() => {
    if (open) form.resetFields();
  }, [open]);

  const onFinish = (values: any) => {
    if (loading) return;
    setLoading(true);
    exam
      .quRepoSave({ code: values.code, title: values.title, remark: values.remark })
      .then(() => {
        message.success("保存成功");
        onCancel();
      })
      .finally(() => setLoading(false));
  };

  return (
    <Modal
      title="新建题库"
      open={open}
      onCancel={onCancel}
      onOk={() => form.submit()}
      okButtonProps={{ loading }}
      width={480}
      destroyOnClose
    >
      <Form form={form} layout="vertical" onFinish={onFinish}>
        <Form.Item name="code" label="编码">
          <Input placeholder="选填" />
        </Form.Item>
        <Form.Item name="title" label="标题" rules={[{ required: true, message: "请输入标题" }]}>
          <Input placeholder="请输入题库标题" />
        </Form.Item>
        <Form.Item name="remark" label="备注">
          <Input.TextArea rows={2} placeholder="选填" />
        </Form.Item>
      </Form>
    </Modal>
  );
};
