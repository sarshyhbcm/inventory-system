<template>
  <el-main :style="{ height: mianHeight + 'px' }">
    <!-- 数量统计 -->
    <el-row
        :gutter="20"
        type="flex"
        justify="center"
        style="margin-bottom: 40px"
    >
      <el-col :span="6">
        <div class="show-header" style="background: rgb(45, 183, 245)">
          <div class="show-num">{{ countData.userCount }}</div>
          <div class="bottom-text">用户总数</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="show-header" style="background: rgb(237, 64, 20)">
          <div class="show-num">{{ countData.goodsCount }}</div>
          <div class="bottom-text">商品总数</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="show-header">
          <div class="show-num">{{ countData.supplierCount }}</div>
          <div class="bottom-text">物资种类</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="show-header" style="background: rgb(255, 153, 0)">
          <div class="show-num">{{ countData.orderCount }}</div>
          <div class="bottom-text">订单总数</div>
        </div>
      </el-col>
    </el-row>
    <div style="display: flex;">
      <el-card style="flex: 1;">
        <template #header>
          <div class="card-header">
            <span style="color: #000000; font-weight: 600; margin-bottom: 10px">订单统计</span>
          </div>
        </template>
        <div ref="myChart" :style="{ width: '400px', height: '300px' }"></div>
      </el-card>
      <el-card style="margin-left: 20px;flex: 1;">
        <template #header>
          <div class="card-header">
            <span style="color: #000000; font-weight: 600; margin-bottom: 10px">热门商品</span>
          </div>
        </template>
        <div ref="myChart1" :style="{ width: '400px', height: '300px' }"></div>
      </el-card>
      <el-card style="margin-left: 20px;flex: 1;">
        <template #header>
          <div class="card-header">
            <span style="color: #000000; font-weight: 600; margin-bottom: 10px">供应商占比</span>
          </div>
        </template>
        <div ref="myChart2" :style="{ width: '400px', height: '300px' }"></div>
      </el-card>
    </div>
    <el-card class="box-card" style="margin-top: 30px">
      <div slot="header" class="clearfix">
        <span style="color: #000000; font-weight: 600; margin-bottom: 10px"
        >公告列表</span
        >
        <el-divider></el-divider>
      </div>
      <div class="text item" v-for="item in noticeList" :key="item.noticeId">
        <span style="font-weight: 600; font-size: 14px">{{ item.title }}</span
        ><span style="margin-left: 30px; font-size: 14px">{{ item.noticeText }}</span
        ><span style="margin-left: 30px; font-size: 14px; color: #909399">{{ item.createTime }}</span>
        <el-divider></el-divider>
      </div>
      <div class="text item">
        <el-divider></el-divider>
      </div>
    </el-card>
  </el-main>
</template>
<script setup lang='ts'>
import { ref, nextTick, onMounted } from 'vue'
import useInstance from '@/hooks/useInstance';
import { getCountApi, getSaleCountApi, getHotGoodsApi } from '@/api/dashboard/index.ts';
import { getListApi } from '@/api/sys_notice/index.ts';
const mianHeight = ref(0)
const { global } = useInstance()
const myChart = ref<HTMLElement>();
const myChart1 = ref<HTMLElement>();
const myChart2 = ref<HTMLElement>();

// 四个统计数字
const countData = ref({
  userCount: 0,
  goodsCount: 0,
  supplierCount: 0,
  orderCount: 0,
});
const getCount = async () => {
  let res = await getCountApi();
  if (res && res.code == 200 && res.data) {
    countData.value = res.data;
  }
};

// 首页公告列表
const noticeList = ref<Array<{ noticeId: string; title: string; noticeText: string; createTime: string }>>([]);
const getNotice = async () => {
  let res = await getListApi({ currentPage: 1, pageSize: 5, keywords: '', total: 0 });
  if (res && res.code == 200) {
    noticeList.value = res.data.records;
  }
};

// 柱状图：按月销售金额
const charts1 = async () => {
  const echartInstance = global.$echarts.init(myChart.value);
  let option = {
    xAxis: {
      type: 'category',
      data: [] as string[]
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        data: [] as number[],
        type: 'bar'
      }
    ]
  };
  let res = await getSaleCountApi();
  if (res && res.code == 200 && res.data) {
    option.xAxis.data = res.data.map((item: any) => item.month);
    option.series[0].data = res.data.map((item: any) => Number(item.total));
  }
  echartInstance.setOption(option);
};

// 饼图：热门商品（按销量前5）
const charts2 = async () => {
  const echartInstance = global.$echarts.init(myChart1.value);
  let option = {
    title: {
      text: '按销量',
      left: 'center'
    },
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '热门商品',
        type: 'pie',
        radius: '50%',
        data: [] as Array<{ value: number; name: string }>,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  };
  let res = await getHotGoodsApi();
  if (res && res.code == 200 && res.data && res.data.byCount) {
    option.series[0].data = res.data.byCount.map((item: any) => ({
      value: Number(item.value),
      name: item.goodsName
    }));
  }
  echartInstance.setOption(option);
};

// 环图：供应商销售额占比（前5）
const charts3 = async () => {
  const echartInstance = global.$echarts.init(myChart2.value);
  let option = {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      top: '5%',
      left: 'center'
    },
    series: [
      {
        name: '供应商销售占比',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '40',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [] as Array<{ value: number; name: string }>
      }
    ]
  };
  let res = await getHotGoodsApi();
  if (res && res.code == 200 && res.data && res.data.bySupplier) {
    option.series[0].data = res.data.bySupplier.map((item: any) => ({
      value: Number(item.value),
      name: item.supplierName
    }));
  }
  echartInstance.setOption(option);
};

onMounted(() => {
  getCount();
  getNotice();
  charts1();
  charts2();
  charts3();
  nextTick(() => {
    mianHeight.value = window.innerHeight - 100
  })
})
</script>
<style scoped lang='scss'>
.bottom-text {
  bottom: 0;
  width: 100%;
  background: rgba(0, 0, 0, 0.1);
  height: 25px;
  line-height: 25px;
  text-align: center;
  position: absolute;
  font-weight: 600;
}
.show-header {
  background: #00c0ef;
  color: #fff;
  height: 80px;
  border-radius: 5px;
  position: relative;
}
.show-num {
  font-size: 38px;
  font-weight: 600;
  padding: 5px;
}
</style>
