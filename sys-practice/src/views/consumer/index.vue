<template>
  <el-main>
    <!-- 搜索栏 -->
    <el-form :model="searchParm" label-width="80px" :inline="true" size="default">
      <el-form-item>
        <el-input v-model="searchParm.consumerName" placeholder="请输入客户名称"></el-input>
      </el-form-item>
      <el-form-item>
        <el-input v-model="searchParm.linkUser" placeholder="请输入联系人"></el-input>
      </el-form-item>
      <el-form-item>
        <el-input v-model="searchParm.linkPhone" placeholder="请输入联系电话"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button icon="Search" plain @click="searchBtn">搜索</el-button>
        <el-button type="danger" icon="Close" plain @click="resetBtn">重置</el-button>
        <el-button type="primary" icon="Plus" @click="addBtn">新增</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table :height="tableHeight" :data="tableList" border stripe>
      <el-table-column prop="consumerName" label="客户名称"></el-table-column>
      <el-table-column prop="address" label="地址"></el-table-column>
      <el-table-column prop="linkUser" label="联系人"></el-table-column>
      <el-table-column prop="linkPhone" label="联系电话"></el-table-column>
      <el-table-column prop="email" label="邮箱"></el-table-column>
      <el-table-column prop="postalCode" label="邮编"></el-table-column>
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag v-if="scope.row.status == '1'" type="danger" size="normal" effect="dark">停止合作</el-tag>
          <el-tag v-if="scope.row.status == '0'" type="success" size="normal" effect="dark">合作中</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间"></el-table-column>
      <el-table-column width="200" align="center" label="操作">
        <template #default="scope">
          <el-button type="primary" icon="Edit" size="small" @click="editBtn(scope.row)">编辑</el-button>
          <el-button type="danger" icon="Delete" size="small" @click="deleteBtn(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
        @size-change="sizeChange"
        @current-change="currentChange"
        :current-page.sync="searchParm.currentPage"
        :page-sizes="[10, 20, 40, 80, 100]"
        :page-size="searchParm.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="searchParm.total"
        background>
    </el-pagination>

    <!-- 新增编辑弹框 -->
    <SysDialog
        :title="dialog.title"
        :height="dialog.height"
        :width="dialog.width"
        :visible="dialog.visible"
        @on-close="onClose"
        @on-confirm="commit">
      <template v-slot:content>
        <el-form :model="addModel" ref="addRef" :rules="rules" label-width="100px" :inline="false" size="default">
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item prop="consumerName" label="客户名称">
                <el-input v-model="addModel.consumerName"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item prop="address" label="地址">
                <el-input v-model="addModel.address"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item prop="linkUser" label="联系人">
                <el-input v-model="addModel.linkUser"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item prop="linkPhone" label="联系电话">
                <el-input v-model="addModel.linkPhone"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item prop="email" label="邮箱">
                <el-input v-model="addModel.email"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item prop="postalCode" label="邮政编码">
                <el-input v-model="addModel.postalCode"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item prop="status" label="状态:">
            <el-radio-group v-model="addModel.status">
              <el-radio :label="'0'">合作中</el-radio>
              <el-radio :label="'1'">停止合作</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import { nextTick, onMounted, reactive, ref } from "vue";
import { ElMessage, type FormInstance } from "element-plus";
import SysDialog from "@/components/SysDialog.vue";
import useDialog from "@/hooks/useDialog";
import useInstance from "@/hooks/useInstance";
import { addApi, getListApi, editApi, deleteApi, type Consumer } from "@/api/consumer/index.ts";

const { global } = useInstance();
const addRef = ref<FormInstance>();
const { dialog, onClose, onShow } = useDialog();

const searchParm = reactive({
  currentPage: 1,
  pageSize: 10,
  consumerName: "",
  linkUser: "",
  linkPhone: "",
  total: 0,
});

const addModel = reactive({
  consumerId: "",
  consumerName: "",
  address: "",
  linkUser: "",
  linkPhone: "",
  email: "",
  postalCode: "",
  status: "",
});

const rules = reactive({
  consumerName: [{ required: true, message: "请填写客户名称", trigger: ["blur", "change"] }],
  address: [{ required: true, message: "请填写地址", trigger: ["blur", "change"] }],
  linkUser: [{ required: true, message: "请填写联系人", trigger: ["blur", "change"] }],
  linkPhone: [{ required: true, message: "请填写联系电话", trigger: ["blur", "change"] }],
  status: [{ required: true, message: "请选择状态", trigger: ["blur", "change"] }],
});

const searchBtn = () => { getList(); };
const resetBtn = () => {
  searchParm.currentPage = 1;
  searchParm.linkPhone = "";
  searchParm.linkUser = "";
  searchParm.consumerName = "";
  getList();
};

const tags = ref("");
// 防止重复提交：请求期间再点"确定"直接忽略
const submitting = ref(false);
// 新增
const addBtn = () => {
  submitting.value = false;
  tags.value = "0";
  dialog.title = "新增客户";
  dialog.height = 230;
  dialog.width = 650;
  addRef.value?.resetFields();
  // 编辑过再点新增：consumerId 没绑表单项，resetFields 清不到，必须手动清空，否则新增主键冲突
  addModel.consumerId = "";
  onShow();
};
// 编辑
const editBtn = (row: Consumer) => {
  tags.value = "1";
  dialog.title = "编辑客户";
  dialog.height = 230;
  dialog.width = 650;
  addRef.value?.resetFields();
  onShow();
  nextTick(() => {
    Object.assign(addModel, row);
  });
};
// 删除
const deleteBtn = async (row: Consumer) => {
  const confirm = await global.$myconfirm('确定删除该数据吗?');
  if (confirm) {
    let res = await deleteApi(row.consumerId);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      getList();
    }
  }
};

const tableList = ref([]);
const getList = async () => {
  let res = await getListApi(searchParm);
  if (res && res.code == 200) {
    tableList.value = res.data.records;
    searchParm.total = res.data.total;
  }
};
const sizeChange = (size: number) => {
  searchParm.pageSize = size;
  searchParm.currentPage = 1;
  getList();
};
const currentChange = (page: number) => {
  searchParm.currentPage = page;
  getList();
};

const commit = () => {
  if (submitting.value) return;
  addRef.value?.validate(async (valid) => {
    if (valid) {
      submitting.value = true;
      try {
        let res = null;
        if (tags.value == "0") {
          res = await addApi(addModel);
        } else {
          res = await editApi(addModel);
        }
        if (res && res.code == 200) {
          ElMessage.success(res.msg);
          onClose();
          getList();
        }
      } finally {
        submitting.value = false;
      }
    }
  });
};

const tableHeight = ref(0);
onMounted(() => {
  nextTick(() => {
    tableHeight.value = window.innerHeight - 230;
  });
  getList();
});
</script>

<style scoped></style>
