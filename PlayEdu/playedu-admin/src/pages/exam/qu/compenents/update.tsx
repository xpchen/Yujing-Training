import React, { useState, useEffect } from "react";
import {
  Modal,
  Form,
  Input,
  Select,
  Button,
  message,
  Space,
  Radio,
  Checkbox,
  Spin,
} from "antd";
import { PlusOutlined, MinusCircleOutlined } from "@ant-design/icons";
import { exam } from "../../../../api/index";

interface PropInterface {
  id: string;
  open: boolean;
  onCancel: () => void;
}

const QU_TYPE_OPTIONS = [
  { label: "单选", value: 1 },
  { label: "多选", value: 2 },
  { label: "判断", value: 3 },
  { label: "简答", value: 4 },
];

export const QuUpdate: React.FC<PropInterface> = ({ id, open, onCancel }) => {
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
        .quDetail(id)
        .then((res: any) => {
          const d = res.data || {};
          const answerList = d.answerList || [];
          if (answerList.length === 0 && (d.quType === 1 || d.quType === 2)) {
            answerList.push({ content: "", isRight: false });
          }
          form.setFieldsValue({
            quType: d.quType ?? 1,
            content: d.content || "",
            image: d.image || "",
            video: d.video || "",
            remark: d.remark || "",
            analysis: d.analysis || "",
            answerList,
            repoIds: d.repoIds || [],
          });
        })
        .finally(() => setInit(false));
    }
  }, [open, id]);

  const onFinish = (values: any) => {
    if (loading) return;
    const quType = values.quType ?? 1;
    const answerList = (values.answerList || [])
      .filter((a: any) => a.content && String(a.content).trim())
      .map((a: any) => ({
        id: a.id,
        quId: id,
        content: a.content,
        isRight: !!a.isRight,
        image: a.image || "",
        analysis: a.analysis || "",
      }));
    if ((quType === 1 || quType === 2) && answerList.length === 0) {
      message.warning("请至少添加一个选项");
      return;
    }
    setLoading(true);
    const body = {
      id,
      quType,
      content: values.content || "",
      image: values.image || "",
      video: values.video || "",
      remark: values.remark || "",
      analysis: values.analysis || "",
      answerList,
      repoIds: values.repoIds || [],
    };
    exam
      .quSave(body)
      .then(() => {
        message.success("保存成功");
        onCancel();
      })
      .finally(() => setLoading(false));
  };

  return (
    <Modal
      title="编辑题目"
      open={open}
      onCancel={onCancel}
      onOk={() => form.submit()}
      okButtonProps={{ loading }}
      width={680}
      destroyOnClose
    >
      {init ? (
        <div className="text-center mt-30">
          <Spin />
        </div>
      ) : (
        <Form form={form} layout="vertical" onFinish={onFinish}>
          <Form.Item name="quType" label="题型" rules={[{ required: true }]}>
            <Select options={QU_TYPE_OPTIONS} style={{ width: 120 }} />
          </Form.Item>
          <Form.Item name="content" label="题干" rules={[{ required: true, message: "请输入题干" }]}>
            <Input.TextArea rows={3} placeholder="请输入题干" />
          </Form.Item>
          <Form.Item name="image" label="图片URL">
            <Input placeholder="选填" />
          </Form.Item>
          <Form.Item name="video" label="视频URL">
            <Input placeholder="选填" />
          </Form.Item>
          <Form.Item name="remark" label="备注">
            <Input placeholder="选填" />
          </Form.Item>
          <Form.Item name="analysis" label="解析">
            <Input.TextArea rows={2} placeholder="选填" />
          </Form.Item>
          <Form.Item name="repoIds" label="所属题库">
            <Select
              mode="multiple"
              placeholder="选择题库"
              allowClear
              options={repoOptions}
              showSearch
              optionFilterProp="label"
              style={{ width: "100%" }}
            />
          </Form.Item>
          <Form.Item
            noStyle
            shouldUpdate={(_, v) => v.quType === 1 || v.quType === 2}
          >
            {({ getFieldValue }) =>
              getFieldValue("quType") === 1 || getFieldValue("quType") === 2 ? (
                <Form.Item label="选项">
                  <Form.List name="answerList">
                    {(fields, { add, remove }) => (
                      <>
                        {fields.map(({ key, name, ...rest }) => (
                          <Space key={key} align="start" style={{ marginBottom: 8 }}>
                            <Form.Item {...rest} name={[name, "content"]} style={{ marginBottom: 0, minWidth: 200 }}>
                              <Input placeholder="选项内容" />
                            </Form.Item>
                            <Form.Item {...rest} name={[name, "isRight"]} valuePropName="checked" style={{ marginBottom: 0 }}>
                              {getFieldValue("quType") === 1 ? (
                                <Radio.Group>
                                  <Radio value={true}>正确</Radio>
                                  <Radio value={false}>错误</Radio>
                                </Radio.Group>
                              ) : (
                                <Checkbox>正确</Checkbox>
                              )}
                            </Form.Item>
                            <MinusCircleOutlined onClick={() => remove(name)} />
                          </Space>
                        ))}
                        <Button type="dashed" onClick={() => add()} icon={<PlusOutlined />}>
                          添加选项
                        </Button>
                      </>
                    )}
                  </Form.List>
                </Form.Item>
              ) : null
            }
          </Form.Item>
        </Form>
      )}
    </Modal>
  );
};
