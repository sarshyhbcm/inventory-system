<template>
  <el-upload
      action="#"
      list-type="picture-card"
      :auto-upload="false"
      ref="uploadRef"
      :on-change="uploadFile"
      :on-remove="handleRemove"
      :file-list="fileList"
      :limit="3"
      :on-exceed="moreLimit"
      :on-preview="handlePreview"
  >
    <el-icon><Plus /></el-icon>
  </el-upload>
  <el-dialog v-model="dialogVisible">
    <img w-full :src="dialogImageUrl" alt="Preview Image" />
  </el-dialog>
</template>

<script setup lang="ts">
import { uploadImageApi } from "@/api/img/index.ts";
import { ref } from "vue";
import { Plus } from "@element-plus/icons-vue";
import { type NewType } from "@/type/BaseType";
import { ElMessage, type UploadFile, type UploadUserFile, type UploadFiles } from "element-plus";

const emits = defineEmits(['getImg'])
const uploadRef = ref();
const dialogImageUrl = ref("");
const dialogVisible = ref(false);

type PropType = {
  fileList: UploadUserFile[];
  oldUrl: Array<{ url: string }>;
};

const props = withDefaults(defineProps<PropType>(), {
  fileList: () => [],
  oldUrl: () => [],
});

const newImgRes = ref<NewType>({
  newImgUrl: [],
  deleteUrl: [],
});

// 删除图片：区分"删旧图"和"删刚传的图"
const handleRemove = (file: UploadFile) => {
  if (props.oldUrl.some(item => item.url === file.name)) {
    newImgRes.value.deleteUrl.push({ url: file.name });
    emits("getImg", newImgRes.value);
  } else {
    // 刚上传的图 file.name 是完整访问地址，而 newImgUrl 里存的是相对路径，去掉域名前缀再比对
    const relativeName = file.name.replace(import.meta.env.VITE_BASE_API_IMG, "");
    let images = newImgRes.value.newImgUrl.filter((item) => item.url != relativeName);
    newImgRes.value.newImgUrl = images;
    emits("getImg", newImgRes.value);
  }
};

const moreLimit = (files: File[], uploadFiles: UploadFiles) => {
  ElMessage.warning("最多只能上传3张图片!");
};

// 点击图片预览
const handlePreview = (file: UploadFile) => {
  dialogImageUrl.value = file.url || "";
  dialogVisible.value = true;
};

// 选完图片立即上传到后端
const uploadFile = async (file: any) => {
  const typeArr = ["image/png", "image/gif", "image/jpeg", "image/jpg"];
  const isImg = typeArr.indexOf(file.raw.type) !== -1;
  const isMore3M = file.size / 1024 / 1024 < 3;
  if (!isImg) {
    ElMessage.warning("只能上传图片类型!");
    uploadRef.value?.clearFiles();
    return;
  }
  if (!isMore3M) {
    ElMessage.warning("图片大小不能超过3M!");
    uploadRef.value?.clearFiles();
    return;
  }
  const formData = new FormData();
  formData.append("file", file.raw);
  const res = await uploadImageApi(formData);
  if (res && res.code == 200 && res.data) {
    ElMessage.success('图片上传成功');
    file.name = import.meta.env.VITE_BASE_API_IMG + res.data;
    newImgRes.value.newImgUrl.push({ url: res.data });
    emits('getImg', newImgRes.value);
  }
};

const clearimg = () => {
  uploadRef.value?.clearFiles();
  newImgRes.value.deleteUrl = [];
  newImgRes.value.newImgUrl = [];
}

defineExpose({ clearimg })
</script>
