<template>
  <div class="test-vis">
    <h2>运行状态展示模块</h2>
    <div class="factory-layout">
      <div class="device" v-for="device in devices" :key="device.id">
        {{ device.id }} - {{ device.name }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';

const devices = ref([]);

onMounted(() => {
  devices.value = [
    { id: 'T1', name: '加工设备T1' },
    { id: 'T2', name: '加工设备T2' },
    { id: 'HC1', name: '加工设备HC1' },
    { id: 'HC2', name: '加工设备HC2' },
    { id: 'P1', name: '上料P1' },
    { id: 'P2', name: '下料P2' }
  ];
});
</script>

<style scoped>
.test-vis {
  padding: 20px;
}

.factory-layout {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 20px;
}

.device {
  padding: 15px 25px;
  background: #2196F3;
  color: white;
  border-radius: 8px;
}
</style>
