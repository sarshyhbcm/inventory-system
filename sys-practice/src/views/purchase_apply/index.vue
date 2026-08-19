<template>
  <el-main>
    <!-- 搜索栏 -->
    <el-form :model="searchParm" label-width="80px" :inline="true" size="default">
      <el-form-item>
        <el-input placeholder="请输入供应商的名称" v-model="searchParm.supplierName"></el-input>
      </el-form-item>
      <el-form-item>
        <el-input placeholder="请输入商品名称" v-model="searchParm.goodsName"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button icon="Search" @click="searchBtn">搜索</el-button>
        <el-button type="danger" @click="resetBtn" plain icon="Close">重置</el-button>
        <el-button icon="Plus" type="primary" @click="addBtn">新增</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table :height="tableHeight" :data="tableList" border stripe>
      <el-table-column prop="goodsName" label="采购商品"></el-table-column>
      <el-table-column prop="supplierName" label="供应商"></el-table-column>
      <el-table-column prop="purchasePrice" label="采购单价"></el-table-column>
      <el-table-column prop="purchaseCount" label="采购数量"></el-table-column>
      <el-table-column prop="nickName" label="申请人"></el-table-column>
      <el-table-column prop="approveUser" label="审批人"></el-table-column>
      <el-table-column prop="status" label="审批状态">
        <template #default="scope">
          <el-tag v-if="scope.row.status == '0'" type="primary" size="default" effect="dark">待审批</el-tag>
          <el-tag v-if="scope.row.status == '1'" type="success" size="default" effect="dark">已审批</el-tag>
          <el-tag v-if="scope.row.status == '2'" type="danger" size="default" effect="dark">已拒绝</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="270" align="center">
        <template #default="scope">
          <el-button type="primary" icon="Edit" size="small" @click="editBtn(scope.row)">编辑</el-button>
          <el-button type="warning" icon="Edit" size="small" @click="applyBtn(scope.row)">审批</el-button>
          <el-button type="danger" icon="Delete" size="small" @click="deleteBtn(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
        @size-change="sizeChange" @current-change="currentChange"
        :current-page.sync="searchParm.currentPage"
        :page-sizes="[20, 40, 80, 100]" :page-size="searchParm.pageSize"
        layout="total, sizes, prev, pager, next, jumper" :total="searchParm.total" background>
    </el-pagination>

    <!-- 新增编辑弹框 -->
    <SysDialog :title="dialog.title" :width="dialog.width" :height="dialog.height"
               :visible="dialog.visible" @onClose="onClose" @onConfirm="commit">
      <template v-slot:content>
        <el-form :model="addModel" ref="addRef" :rules="rules" label-width="80px" :inline="false" size="default">
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item prop="supplierId" label="供应商:">
                <el-select @change="supChange" style="width: 100%" v-model="addModel.supplierId" placeholder="请选择供应商">
                  <el-option v-for="item in options" :key="item['value']" :label="item['label']" :value="item['value']"/>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item prop="goodsId" label="商品:">
                <el-select style="width: 100%" v-model="addModel.goodsId" placeholder="请选择商品">
                  <el-option v-for="item in goodsoptions" :key="item['value']" :label="item['label']" :value="item['value']"/>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item prop="purchasePrice" label="采购价格">
                <el-input v-model="addModel.purchasePrice"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item prop="purchaseCount" label="采购数量">
                <el-input v-model="addModel.purchaseCount"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, nextTick } from "vue";
import SysDialog from "@/components/SysDialog.vue";
import useDialog from "@/hooks/useDialog";
import { ElMessage, ElMessageBox, type FormInstance } from "element-plus";
import { selectListApi, selectGoodsListApi } from "@/api/goods/index.ts";
import { addApi, getListApi, editApi, deleteApi, doApplyApi, type PurchaseApply } from "@/api/purchase_apply/index.ts";
import { userStore } from "@/stores/user/index.ts";
import useInstance from "@/hooks/useInstance";

const { global } = useInstance();
const store = userStore();
const addRef = ref<FormInstance>();
const { dialog, onClose, onShow } = useDialog();

const searchParm = reactive({
  currentPage: 1, pageSize: 10, goodsName: "", supplierName: "", total: 0,
});

const addModel = reactive({
  applyId: "", supplierId: "", goodsId: "", purchasePrice: "", purchaseCount: "",
  applyUser: store.getUserId, approveUser: "", status: ""
});

const supplierId = ref("");
// 选供应商后，按供应商查商品
const supChange = (id: string) => {
  supplierId.value = id;
  addModel.goodsId = "";
  selectGoodsList();
};

const rules = reactive({
  supplierId: [{ required: true, message: "请选择供应商", trigger: "change" }],
  goodsId: [{ required: true, message: "请选择商品", trigger: "change" }],
  purchasePrice: [{ required: true, message: "请输入采购价格", trigger: "change" }],
  purchaseCount: [{ required: true, message: "请输入采购数量", trigger: "change" }],
});

const options = ref([]);
const selectList = async () => {
  let res = await selectListApi();
  if (res && res.code == 200) {
    options.value = res.data;
  }
};

const goodsoptions = ref([]);
const selectGoodsList = async () => {
  let res = await selectGoodsListApi(supplierId.value);
  if (res && res.code == 200) {
    goodsoptions.value = res.data;
  }
};

const searchBtn = () => { getList(); };
const resetBtn = () => {
  searchParm.currentPage = 1;
  searchParm.goodsName = '';
  searchParm.supplierName = '';
  getList();
};

const tags = ref("");
const addBtn = () => {
  tags.value = "0";
  addModel.applyId = "";
  dialog.title = "新增采购申请";
  dialog.height = 180;
  selectList();
  onShow();
};

const editBtn = (row: PurchaseApply) => {
  if (row.status == '1') {
    ElMessage.warning('已审批通过，不能编辑!');
    return;
  }
  tags.value = "1";
  dialog.title = "编辑采购申请";
  dialog.height = 180;
  selectList();
  onShow();
  nextTick(() => {
    Object.assign(addModel, row);
    addModel.status = '0';
  });
  addRef.value?.resetFields();
};

const deleteBtn = async (row: PurchaseApply) => {
  const confirm = await global.$myconfirm('确定删除该数据吗?');
  if (confirm) {
    let res = await deleteApi(row.applyId);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      getList();
    }
  }
};

// 审批：ElMessageBox 弹窗，确认=同意，取消=拒绝，必须填备注
const applyBtn = (row: PurchaseApply) => {
  if (row.status == '1') {
    ElMessage.warning('已审批通过，不能重复审批!');
    return;
  }
  ElMessageBox.prompt("", "采购审批", {
    distinguishCancelAndClose: true,
    confirmButtonText: "同意采购",
    cancelButtonText: "拒绝采购",
    inputPattern: /^.+$/,
    inputErrorMessage: "请填写审批备注",
    inputPlaceholder: "请填写审批备注",
    beforeClose: async (action, instance, done) => {
      if (action === "confirm") {
        let res = await doApplyApi({
          applyId: row.applyId, type: "0", reason: instance.inputValue, approveUser: store.getNickName
        });
        if (res && res.code == 200) {
          getList();
          ElMessage.success(res.msg);
          done();
        }
      } else if (action === "cancel") {
        let res = await doApplyApi({
          applyId: row.applyId, type: "1", reason: instance.inputValue, approveUser: store.getNickName
        });
        if (res && res.code == 200) {
          getList();
          ElMessage.success(res.msg);
          done();
        }
      }
      done();
    },
  });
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
  searchParm.pageSize = size; searchParm.currentPage = 1; getList();
};
const currentChange = (page: number) => {
  searchParm.currentPage = page; getList();
};

const commit = () => {
  addRef.value?.validate(async (valid: boolean) => {
    if (valid) {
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
    }
  });
};

const tableHeight = ref(0);
onMounted(() => {
  getList();
  nextTick(() => {
    tableHeight.value = window.innerHeight - 230;
  });
});
</script>

<style scoped></style>
