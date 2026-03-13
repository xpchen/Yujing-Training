import React, { useState, useEffect } from "react";
import { Modal, Form, Input, message, Spin } from "antd";
import { exam } from "../../../../api/index";

interface PropInterface {
  id: string;
  open: boolean;
  onCancel: () => void;
}

export const QuRepoUpdate: React.FC<PropInterface> = ({ id, open, onCancel }) => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [init, setInit] = useState(true);

  useEffect(() => {
    if (open && id) {
      setInit(true);
      exam
        .quRepoDetail(id)
        .then((res: any) => {
          const d = res.data || {};
          form.setFieldsValue({
            code: d.code || "",
            title: d.title || "",
            remark: d.remark || "",
          });
        })
        .finally(() => setInit(false));
    }
  }, [open, id]);

  const onFinish = (values: any) => {
    if (loading) return;
    setLoading(true);
    exam
      .quRepoSave({
        id,
        code: values.code,
        title: values.title,
        remark: values.remark,
      })
      .then(() => {
        message.success("保存成功");
        onCancel();
      })
      .finally(() => setLoading(false));
  };

  return (
    <Modal
      title="编辑题库"
      open={open}
      onCancel={onCancel}
      onOk={() => form.submit()}
      okButtonProps={{ loading }}
      width={480}
      destroyOnClose
    >
      {init ? (
        <div className="text-center mt-30">
          <Spin />
        </div>
      ) : (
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
      )}
    </Modal>
  );
};
