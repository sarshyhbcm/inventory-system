<template>
  <el-main>
    <!-- 搜索栏 -->
    <el-form :model="searchParm" :inline="true" size="default">
      <el-form-item>
        <el-input placeholder="请输入关键字" v-model="searchParm.keywords"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button icon="Search" @click="searchBtn">搜索</el-button>
        <el-button icon="Close" type="danger" plain @click="resetBtn">重置</el-button>
        <el-button v-permission="['sys:sysNotice:add']" icon="Plus" type="primary" @click="addBtn">新增</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table :height="tableHeight" :data="tableList" border stripe>
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="noticeText" label="内容" />
      <el-table-column prop="createTime" label="创建时间" />
      <el-table-column label="操作" width="200" align="center">
        <template #default="scope">
          <el-button v-permission="['sys:sysNotice:edit']" type="primary" icon="Edit" size="small" @click="editBtn(scope.row)">编辑</el-button>
          <el-button v-permission="['sys:sysNotice:delete']" type="danger" icon="Delete" size="small" @click="deleteBtn(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
        @size-change="sizeChange" @current-change="currentChange"
        :current-page.sync="searchParm.currentPage"
        :page-sizes="[10, 20, 40, 80, 100]" :page-size="searchParm.pageSize"
        layout="total, sizes, prev, pager, next, jumper" :total="searchParm.total" background>
    </el-pagination>

    <!-- 新增编辑弹框 -->
    <SysDialog :title="dialog.title" :width="dialog.width" :visible="dialog.visible"
               :height="dialog.height" @onClose="onClose" @onConfirm="commit">
      <template v-slot:content>
        <el-form :model="addModel" ref="addRef" :rules="rules" label-width="80px" :inline="false" size="default">
          <el-form-item prop="title" label="标题">
            <el-input v-model="addModel.title" />
          </el-form-item>
          <el-form-item prop="noticeText" label="内容">
            <el-input v-model="addModel.noticeText" />
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import { nextTick, onMounted, reactive, ref } from "vue";
import SysDialog from "@/components/SysDialog.vue";
import useDialog from "@/hooks/useDialog";
import { addApi, editApi, deleteApi, getListApi, type SysNotice } from "@/api/sys_notice/index.ts";
import { ElMessage, type FormInstance } from "element-plus";
import useInstance from "@/hooks/useInstance";

const { global } = useInstance();
const addRef = ref<FormInstance>();
const { dialog, onClose, onShow } = useDialog();

const searchParm = reactive({
  currentPage: 1, pageSize: 10, total: 0, keywords: "",
});
const addModel = reactive({
  noticeId: "", title: "", noticeText: "",
});
const rules = reactive({
  title: [{ required: true, message: "不能为空", trigger: ["blur", "change"] }],
  noticeText: [{ required: true, message: "不能为空", trigger: ["blur", "change"] }],
});

const searchBtn = () => {
  searchParm.currentPage = 1;
  getList();
};
const resetBtn = () => {
  searchParm.currentPage = 1;
  searchParm.keywords = '';
  getList();
};

const tags = ref("");
// 防止重复提交：请求期间再点"确定"直接忽略
const submitting = ref(false);
const addBtn = () => {
  submitting.value = false;
  addRef.value?.resetFields();
  addModel.noticeId = "";
  tags.value = "0";
  dialog.title = "新增";
  dialog.height = 160;
  onShow();
};
const editBtn = (row: SysNotice) => {
  submitting.value = false;
  tags.value = "1";
  addRef.value?.resetFields();
  dialog.title = "编辑";
  dialog.height = 160;
  onShow();
  nextTick(() => {
    Object.assign(addModel, row);
  });
};

const deleteBtn = async (row: SysNotice) => {
  let confirm = await global.$myconfirm("确定删除该数据吗?");
  if (confirm) {
    let res = await deleteApi(row.noticeId);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      getList();
    }
  }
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
          getList();
          ElMessage.success(res.msg);
          onClose();
        }
      } finally {
        submitting.value = false;
      }
    }
  });
};

const tableList = ref([]);
const tableHeight = ref(0);
const getList = async () => {
  let res = await getListApi(searchParm);
  if (res && res.code == 200) {
    tableList.value = res.data.records;
    searchParm.total = res.data.total;
  }
};
const sizeChange = (size: number) => {
  searchParm.pageSize = size;
  getList();
};
const currentChange = (page: number) => {
  searchParm.currentPage = page;
  getList();
};
onMounted(() => {
  getList();
  nextTick(() => {
    tableHeight.value = window.innerHeight - 230;
  });
});
</script>

<style scoped></style>
