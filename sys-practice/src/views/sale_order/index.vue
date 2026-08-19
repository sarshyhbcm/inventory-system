<template>
  <el-main>
    <!-- 搜索栏 -->
    <el-form :model="searchParm" :inline="true" size="default">
      <el-form-item>
        <el-input placeholder="请录入销售人姓名" v-model="searchParm.nickName"></el-input>
      </el-form-item>
      <el-form-item>
        <el-input placeholder="请录入供应商名称" v-model="searchParm.supplierName"></el-input>
      </el-form-item>
      <el-form-item>
        <el-input placeholder="请录入商品名称" v-model="searchParm.goodsName"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button icon="Search" @click="searchBtn">搜索</el-button>
        <el-button icon="Close" type="danger" plain @click="resetBtn">重置</el-button>
        <el-button icon="Plus" type="primary" @click="addBtn">录入订单</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table :height="tableHeight" :data="tableList" border stripe>
      <el-table-column width="190" prop="orderId" label="订单号"></el-table-column>
      <el-table-column prop="goodsName" label="销售商品"></el-table-column>
      <el-table-column prop="supplierName" label="供应商"></el-table-column>
      <el-table-column prop="originalPrice" label="原销售金额"></el-table-column>
      <el-table-column prop="originalCount" label="原销售数量"></el-table-column>
      <el-table-column prop="salePrice" label="实际销售金额"></el-table-column>
      <el-table-column prop="saleCount" label="实际销售数量"></el-table-column>
      <el-table-column label="优惠金额">
        <template #default="scope">
          {{ (Number(scope.row.originalPrice || 0) * (1 - Number(scope.row.discount || 1))).toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column prop="nickName" label="销售员"></el-table-column>
      <el-table-column prop="status" label="是否确定">
        <template #default="scope">
          <el-tag v-if="scope.row.status == '0'" type="warning" size="default" effect="dark">待确定</el-tag>
          <el-tag v-if="scope.row.status == '1'" type="primary" size="default" effect="dark">已确定</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="payStatus" label="支付状态" width="90">
        <template #default="scope">
          <el-tag v-if="scope.row.payStatus == '0'" type="danger" size="default">未支付</el-tag>
          <el-tag v-if="scope.row.payStatus == '1'" type="success" size="default">已支付</el-tag>
          <el-tag v-if="scope.row.payStatus == '2'" type="info" size="default">已退款</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="550" align="center">
        <template #default="scope">
          <el-button v-if="scope.row.status == '0'" type="primary" icon="Edit" size="small" @click="editBtn(scope.row)">编辑</el-button>
          <el-button v-if="scope.row.status == '0'" type="success" icon="Edit" size="small" @click="confirmBtn(scope.row)">确认订单</el-button>
          <el-button v-if="scope.row.status == '1' && scope.row.payStatus == '0'"
                     type="success" icon="Money" size="small" @click="payBtn(scope.row)">收款</el-button>
          <el-button v-if="scope.row.status == '1'" type="warning" icon="Edit" size="small" :disabled="scope.row.saleCount <= 0 || scope.row.salePrice <= 0" @click="returnBtn(scope.row)">退货</el-button>
          <el-button v-if="scope.row.status == '1'" type="info" icon="Tickets" size="small" @click="returnListBtn(scope.row)">退货记录</el-button>
          <el-button v-if="scope.row.status == '0'" type="danger" icon="Edit" size="small" @click="deleteBtn(scope.row)">删除</el-button>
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
               :height="dialog.height" @on-close="onClose" @on-confirm="commit">
      <template v-slot:content>
        <el-form :model="addModel" ref="addRef" :rules="rules" label-width="100px" :inline="false" size="default">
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
                <el-select @change="goodsChange" style="width: 100%" v-model="addModel.goodsId" placeholder="请选择商品">
                  <el-option v-for="item in goodsoptions" :key="item['value']" :label="item['label']" :value="item['value']"/>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item prop="saleUnitPrice" label="原价单价:">
                <el-input readonly v-model="addModel.saleUnitPrice" placeholder="选择商品后自动带出"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item prop="actualUnitPrice" label="实际单价:">
                <el-input v-model="addModel.actualUnitPrice"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item prop="saleCount" label="销售数量:">
                <el-input v-model="addModel.saleCount"></el-input>
                <div v-if="currentStock > 0" style="font-size: 12px; color: #909399; line-height: 1.5;">当前库存：{{ currentStock }} 件</div>
                <div v-if="stockNotEnough" style="font-size: 12px; color: #f56c6c; line-height: 1.5;">库存不足！当前库存仅 {{ currentStock }} 件</div>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="优惠金额:">
                <el-input readonly :value="discountAmount"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="原销售金额:">
                <el-input readonly :value="originalAmount"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="实际销售金额:">
                <el-input readonly :value="actualAmount"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>
    </SysDialog>

    <!-- 退货弹框 -->
    <el-dialog v-model="dialogFormVisible" title="退货信息" width="620px">
      <el-form :model="returnModel" ref="returnRef" :rules="returnRules" label-width="90px">
        <el-form-item prop="goodsName" label="退货商品">
          <el-input readonly v-model="returnModel.goodsName"></el-input>
        </el-form-item>
        <el-form-item label="可退数量/金额">
          <el-input readonly :value="'数量 ' + (returnRow.saleCount || 0) + ' 件，金额 ' + (returnRow.salePrice || 0) + ' 元'"></el-input>
        </el-form-item>
        <el-form-item prop="returnCount" label="退货数量">
          <el-input v-model="returnModel.returnCount" @input="calcReturnPrice"></el-input>
        </el-form-item>
        <el-form-item prop="returnPrice" label="退货金额">
          <el-input v-model="returnModel.returnPrice"></el-input>
        </el-form-item>
        <el-form-item prop="description" label="退货备注">
          <el-input v-model="returnModel.description"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogFormVisible = false">取消退货</el-button>
          <el-button type="primary" @click="returnCommit">确定退货</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 退货记录弹框 -->
    <el-dialog v-model="returnListVisible" title="退货记录" width="760px">
      <el-table :data="returnList" border stripe>
        <el-table-column prop="goodsName" label="商品"></el-table-column>
        <el-table-column prop="returnCount" label="退货数量"></el-table-column>
        <el-table-column prop="returnPrice" label="退货金额"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status == '0'" type="warning" size="default">待审核</el-tag>
            <el-tag v-if="scope.row.status == '1'" type="success" size="default">已同意</el-tag>
            <el-tag v-if="scope.row.status == '2'" type="danger" size="default">已拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="退货时间"></el-table-column>
        <el-table-column prop="applyUser" label="审核人"></el-table-column>
        <el-table-column prop="description" label="备注"></el-table-column>
      </el-table>
    </el-dialog>
  </el-main>
</template>

<script setup lang="ts">
import { nextTick, onMounted, reactive, ref, computed } from "vue";
import SysDialog from "@/components/SysDialog.vue";
import useDialog from "@/hooks/useDialog";
import { ElMessage, type FormInstance } from "element-plus";
import { selectListApi, selectGoodsListApi } from "@/api/goods/index.ts";
import { userStore } from "@/stores/user/index.ts";
import { addApi, getListApi, editApi, deleteApi, confirmOrderApi, type SaleOrder } from "@/api/sale_order/index.ts";
import { applyReturnApi, getListApi as getReturnListApi } from "@/api/sale_return/index.ts";
import useInstance from "@/hooks/useInstance";

const { global } = useInstance();
const ustore = userStore();
const returnRef = ref<FormInstance>();
const addRef = ref<FormInstance>();
const dialogFormVisible = ref(false);

// 当前退货的订单行（用于可退数量/金额上限）
const returnRow = reactive({ saleCount: 0, salePrice: 0 });
const returnModel = reactive({
  orderId: "", goodsId: "", goodsName: "", returnPrice: "", returnCount: "",
  createUser: "", description: "", status: "0"
});
const returnRules = reactive({
  goodsName: [{ required: true, message: "请输入退货商品", trigger: "change" }],
  description: [{ required: true, message: "请输入退货描述、备注", trigger: "change" }],
  returnPrice: [
    { required: true, message: "请输入退货金额", trigger: "change" },
    {
      validator: (_rule: any, value: string, callback: any) => {
        if (value && Number(value) > Number(returnRow.salePrice)) {
          callback(new Error("退货金额不能超过可退金额 " + returnRow.salePrice + " 元"));
        } else {
          callback();
        }
      }, trigger: "change"
    }
  ],
  returnCount: [
    { required: true, message: "请输入退货数量", trigger: "change" },
    {
      validator: (_rule: any, value: string, callback: any) => {
        if (value && Number(value) > Number(returnRow.saleCount)) {
          callback(new Error("退货数量不能超过可退数量 " + returnRow.saleCount + " 件"));
        } else {
          callback();
        }
      }, trigger: "change"
    }
  ],
});

const { dialog, onClose, onShow } = useDialog();
const searchParm = reactive({
  currentPage: 1, pageSize: 10, goodsName: "", nickName: "", supplierName: "", total: 0
});
const addModel = reactive({
  orderId: "", goodsId: "", goodsName: "", supplierId: "", saleUnitPrice: "",
  actualUnitPrice: "", saleCount: "", status: "0", saleUser: ""
});
const supplierId = ref("");
// 当前选中商品的库存（录入时提示用）
const currentStock = ref(0);

// 原销售金额 = 原价单价 × 数量
const originalAmount = computed(() => {
  const price = Number(addModel.saleUnitPrice || 0);
  const count = Number(addModel.saleCount || 0);
  return (price * count).toFixed(2);
});
// 实际销售金额 = 实际单价 × 数量
const actualAmount = computed(() => {
  const price = Number(addModel.actualUnitPrice || 0);
  const count = Number(addModel.saleCount || 0);
  return (price * count).toFixed(2);
});
// 优惠金额 = 原销售金额 - 实际销售金额
const discountAmount = computed(() => {
  return (Number(originalAmount.value) - Number(actualAmount.value)).toFixed(2);
});
// 销售数量超过库存时给出警告（确认订单时后端还会真正拦截）
const stockNotEnough = computed(() => {
  return currentStock.value > 0 && Number(addModel.saleCount || 0) > currentStock.value;
});

const options = ref([]);
const selectList = async () => {
  let res = await selectListApi();
  if (res && res.code == 200) {
    options.value = res.data;
  }
};
const goodsoptions = ref<Array<any>>([]);
const selectGoodsList = async () => {
  let res = await selectGoodsListApi(supplierId.value);
  if (res && res.code == 200) {
    goodsoptions.value = res.data;
  }
};
const supChange = (id: string) => {
  supplierId.value = id;
  addModel.goodsId = "";
  addModel.saleUnitPrice = "";
  addModel.actualUnitPrice = "";
  currentStock.value = 0;
  selectGoodsList();
};
// 选商品后自动带出该商品的原价单价，实际单价默认相同（可改，形成折扣）
const goodsChange = (id: string) => {
  const item = goodsoptions.value.find((it: any) => it.value == id);
  if (item) {
    addModel.saleUnitPrice = item.salePrice;
    addModel.actualUnitPrice = item.salePrice;
    currentStock.value = Number(item.stock) || 0;
  }
};

const rules = reactive({
  supplierId: [{ required: true, message: "请选择供应商", trigger: "change" }],
  goodsId: [{ required: true, message: "请选择商品", trigger: "change" }],
  saleUnitPrice: [{ required: true, message: "请输入原价单价", trigger: "change" }],
  actualUnitPrice: [{ required: true, message: "请输入实际销售单价", trigger: "change" }],
  saleCount: [{ required: true, message: "请输入销售数量", trigger: "change" }],
});

const tags = ref("");
const addBtn = () => {
  tags.value = "0";
  addRef.value?.resetFields();
  addModel.orderId = "";
  addModel.saleUnitPrice = "";
  addModel.actualUnitPrice = "";
  currentStock.value = 0;
  dialog.title = "新增销售订单";
  dialog.width = 760;
  dialog.height = 320;
  onShow();
  selectList();
  addModel.saleUser = ustore.getUserId;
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

const editBtn = (row: SaleOrder) => {
  tags.value = "1";
  addRef.value?.resetFields();
  dialog.title = "编辑销售订单";
  dialog.width = 760;
  dialog.height = 320;
  onShow();
  selectList();
  nextTick(() => {
    Object.assign(addModel, row);
    // 回显：原价单价 = 原销售金额 ÷ 原销售数量；实际单价 = 实际销售金额 ÷ 实际销售数量
    addModel.saleUnitPrice = (Number(row.originalPrice) / Number(row.originalCount || 1)).toFixed(2);
    addModel.actualUnitPrice = (Number(row.salePrice) / Number(row.saleCount || 1)).toFixed(2);
    // 编辑时也加载该供应商的商品列表，带出当前库存
    supplierId.value = row.supplierId;
    selectGoodsList().then(() => {
      const item = goodsoptions.value.find((it: any) => it.value == row.goodsId);
      currentStock.value = item ? Number(item.stock) || 0 : 0;
    });
  });
};

const confirmBtn = async (row: SaleOrder) => {
  const confirm = await global.$myconfirm("请核对单信息，确定之后，信息不能编辑、删除！");
  if (confirm) {
    let res = await confirmOrderApi(row);
    if (res && res.code == 200) {
      getList();
      ElMessage.success(res.msg);
    }
  }
};

// 收款：新窗口打开支付宝支付页
const payBtn = (row: SaleOrder) => {
  window.open('http://localhost:8089/alipay/pay?orderNo=' + row.orderId);
};

// 打开退货弹窗：记录该订单的可退数量/金额
const returnBtn = (row: SaleOrder) => {
  returnRow.saleCount = Number(row.saleCount) || 0;
  returnRow.salePrice = Number(row.salePrice) || 0;
  returnModel.createUser = ustore.getUserId;
  returnModel.orderId = row.orderId;
  returnModel.goodsId = row.goodsId;
  returnModel.goodsName = row.goodsName as string;
  returnModel.returnCount = "";
  returnModel.returnPrice = "";
  returnModel.description = "";
  returnRef.value?.clearValidate();
  dialogFormVisible.value = true;
};
// 输入退货数量后，按订单实际单价自动算退货金额（可再手改）
const calcReturnPrice = () => {
  const count = Number(returnModel.returnCount || 0);
  if (count > 0 && Number(returnRow.saleCount) > 0) {
    const unit = Number(returnRow.salePrice) / Number(returnRow.saleCount);
    returnModel.returnPrice = (unit * count).toFixed(2);
  }
};

const returnCommit = () => {
  returnRef.value?.validate(async (valid) => {
    if (valid) {
      let res = await applyReturnApi(returnModel);
      if (res && res.code == 200) {
        getList();
        dialogFormVisible.value = false;
        ElMessage.success("退货申请已提交，请在【销售退货】页面审核！");
      }
    }
  });
};

// 查看该订单的历史退货记录
const returnListVisible = ref(false);
const returnList = ref([]);
const returnListBtn = async (row: SaleOrder) => {
  let res = await getReturnListApi({
    currentPage: 1, pageSize: 100, goodsName: "", supplierName: "", nickName: "",
    createUser: "", orderId: row.orderId, total: 0
  });
  if (res && res.code == 200) {
    returnList.value = res.data.records;
  }
  returnListVisible.value = true;
};

const searchBtn = () => { getList(); };
const resetBtn = () => {
  searchParm.currentPage = 1;
  searchParm.goodsName = ""; searchParm.nickName = ""; searchParm.supplierName = "";
  getList();
};

const deleteBtn = async (row: SaleOrder) => {
  const confirm = await global.$myconfirm("确定删除该数据吗？");
  if (confirm) {
    let res = await deleteApi(row.orderId);
    if (res && res.code == 200) {
      getList();
      ElMessage.success(res.msg);
    }
  }
};

const commit = () => {
  addRef.value?.validate(async (valid) => {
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
  nextTick(() => {
    tableHeight.value = window.innerHeight - 230;
  });
  getList();
});
</script>

<style scoped></style>
