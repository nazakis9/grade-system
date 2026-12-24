<script setup>
import { ref, onMounted, onBeforeUnmount, watch } from "vue";
import * as echarts from "echarts/core";
import { PieChart, BarChart } from "echarts/charts";
import {
  TooltipComponent,
  GridComponent,
  LegendComponent,
} from "echarts/components";
import { CanvasRenderer } from "echarts/renderers";
echarts.use([
  PieChart,
  BarChart,
  TooltipComponent,
  GridComponent,
  LegendComponent,
  CanvasRenderer,
]);
const props = defineProps({ rows: Array });
const bar = ref(),
  pie = ref();
let a, b, observer;
function draw() {
  const values = props.rows.filter((r) => r.total != null).map((r) => r.total);
  const counts = [0, 0, 0, 0, 0];
  values.forEach(
    (v) => counts[v < 60 ? 0 : v < 70 ? 1 : v < 80 ? 2 : v < 90 ? 3 : 4]++,
  );
  a.setOption({
    tooltip: {},
    grid: { top: 28, bottom: 38, left: 36, right: 20 },
    xAxis: {
      type: "category",
      data: ["<60", "60–69", "70–79", "80–89", "90–100"],
    },
    yAxis: { type: "value", minInterval: 1 },
    series: [
      {
        type: "bar",
        data: counts,
        barMaxWidth: 42,
        color: "#3775cd",
        label: { show: true, position: "top" },
      },
    ],
  });
  b.setOption({
    tooltip: {},
    legend: { bottom: 4 },
    color: ["#30a58a", "#ed9950"],
    series: [
      {
        type: "pie",
        radius: ["40%", "64%"],
        center: ["50%", "44%"],
        label: { formatter: "{d}%" },
        data: [
          { value: values.length - counts[0], name: "及格" },
          { value: counts[0], name: "不及格" },
        ],
      },
    ],
  });
}
watch(() => props.rows, draw);
onMounted(() => {
  a = echarts.init(bar.value);
  b = echarts.init(pie.value);
  draw();
  observer = new ResizeObserver(() => {
    a.resize();
    b.resize();
  });
  observer.observe(bar.value);
  observer.observe(pie.value);
});
onBeforeUnmount(() => {
  observer.disconnect();
  a.dispose();
  b.dispose();
});
</script>
<template>
  <div class="charts">
    <section>
      <h2>总评分数段分布</h2>
      <div ref="bar"></div>
    </section>
    <section>
      <h2>及格比例</h2>
      <div ref="pie"></div>
    </section>
  </div>
</template>
