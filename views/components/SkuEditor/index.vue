<template>
  <div class="sku-editor">
    <el-card shadow="never" class="spec-section">
      <template #header>
        <div class="card-header">
          <span>商品规格</span>
          <el-button type="primary" size="small" :icon="Plus" @click="addSpecGroup">添加规格</el-button>
        </div>
      </template>

      <div v-if="specGroups.length === 0" class="empty-hint">
        暂无规格，点击"添加规格"开始配置。如不需要多规格商品，可直接填写价格和库存。
      </div>

      <div v-for="(group, gIdx) in specGroups" :key="gIdx" class="spec-group">
        <div class="spec-group-header">
          <el-input
            v-model="group.name"
            placeholder="规格名称（如：颜色、尺寸）"
            class="spec-name-input"
            maxlength="10"
            @input="onSpecChange"
          >
            <template #append>
              <el-button :icon="Delete" @click="removeSpecGroup(gIdx)" />
            </template>
          </el-input>
        </div>

        <div class="spec-values">
          <el-tag
            v-for="(val, vIdx) in group.values"
            :key="vIdx"
            closable
            class="spec-tag"
            :disable-transitions="false"
            @close="removeSpecValue(gIdx, vIdx)"
          >
            {{ val }}
          </el-tag>
          <el-input
            v-if="group.inputVisible"
            ref="specValueInputRef"
            v-model="group.inputValue"
            size="small"
            class="spec-value-input"
            @keyup.enter="addSpecValue(gIdx)"
            @blur="addSpecValue(gIdx)"
          />
          <el-button
            v-else
            size="small"
            class="spec-value-add"
            @click="showSpecValueInput(gIdx)"
          >
            + 添加规格值
          </el-button>
        </div>
      </div>

      <div v-if="specGroups.length > 0" class="generate-bar">
        <el-button type="success" :icon="Grid" @click="generateSkuMatrix" :loading="generating">
          生成SKU
        </el-button>
        <span class="sku-count" v-if="skuList.length > 0">
          共 {{ skuList.length }} 个SKU
        </span>
      </div>
    </el-card>

    <el-card v-if="skuList.length > 0" shadow="never" class="sku-table-section">
      <template #header>
        <span>SKU列表</span>
      </template>

      <el-table :data="skuList" border stripe size="small">
        <el-table-column
          v-for="(spec, sIdx) in specGroups"
          :key="sIdx"
          :label="spec.name || ('规格' + (sIdx + 1))"
          :prop="'specs_' + sIdx"
          width="120"
        >
          <template #default="{ row }">
            {{ row.specs[sIdx]?.value || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="SKU编码" prop="skuCode" width="160">
          <template #default="{ row, $index }">
            <el-input v-model="row.skuCode" size="small" placeholder="自动生成" />
          </template>
        </el-table-column>
        <el-table-column label="价格(元)" width="140">
          <template #default="{ row }">
            <el-input-number
              v-model="row.price"
              :min="0"
              :precision="2"
              :step="1"
              size="small"
              controls-position="right"
              class="w-full"
              @change="emitSkuChange"
            />
          </template>
        </el-table-column>
        <el-table-column label="库存" width="120">
          <template #default="{ row }">
            <el-input-number
              v-model="row.stock"
              :min="0"
              :step="1"
              size="small"
              controls-position="right"
              class="w-full"
              @change="emitSkuChange"
            />
          </template>
        </el-table-column>
        <el-table-column label="成本价(元)" width="140">
          <template #default="{ row }">
            <el-input-number
              v-model="row.costPrice"
              :min="0"
              :precision="2"
              :step="1"
              size="small"
              controls-position="right"
              class="w-full"
              @change="emitSkuChange"
            />
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <div v-if="!hasSpecs && !props.hideSimpleForm" class="simple-sku-form">
      <el-card shadow="never">
        <template #header>
          <span>价格与库存</span>
        </template>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="价格(元)">
              <el-input-number
                v-model="simplePrice"
                :min="0"
                :precision="2"
                :step="1"
                controls-position="right"
                class="w-full"
                @change="onSimpleFormChange"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="库存">
              <el-input-number
                v-model="simpleStock"
                :min="0"
                :step="1"
                controls-position="right"
                class="w-full"
                @change="onSimpleFormChange"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="成本价(元)">
              <el-input-number
                v-model="simpleCostPrice"
                :min="0"
                :precision="2"
                :step="1"
                controls-position="right"
                class="w-full"
                @change="onSimpleFormChange"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-card>
    </div>
  </div>
</template>

<script setup name="SkuEditor">
import { ref, reactive, computed, watch, nextTick } from 'vue'
import { Plus, Delete, Grid } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: {
    type: Array,
    default: () => []
  },
  initSpecGroups: {
    type: Array,
    default: () => []
  },
  hideSimpleForm: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue'])

const specValueInputRef = ref([])

const specGroups = reactive([])
const skuList = reactive([])
const generating = ref(false)

const simplePrice = ref(0)
const simpleStock = ref(0)
const simpleCostPrice = ref(0)

const hasSpecs = computed(() => specGroups.length > 0 && specGroups.some(g => g.values.length > 0))

function addSpecGroup() {
  specGroups.push({
    name: '',
    values: [],
    inputVisible: false,
    inputValue: ''
  })
}

function removeSpecGroup(index) {
  specGroups.splice(index, 1)
  if (specGroups.length === 0) {
    skuList.splice(0, skuList.length)
    emitSkuChange()
  } else {
    generateSkuMatrix()
  }
}

function showSpecValueInput(specIndex) {
  const group = specGroups[specIndex]
  group.inputVisible = true
  nextTick(() => {
    const inputs = document.querySelectorAll('.spec-value-input input')
    if (inputs.length > 0) {
      inputs[inputs.length - 1].focus()
    }
  })
}

function addSpecValue(specIndex) {
  const group = specGroups[specIndex]
  const val = group.inputValue?.trim()
  if (!val) {
    group.inputVisible = false
    group.inputValue = ''
    return
  }
  if (group.values.includes(val)) {
    group.inputVisible = false
    group.inputValue = ''
    return
  }
  group.values.push(val)
  group.inputVisible = false
  group.inputValue = ''
}

function removeSpecValue(specIndex, valueIndex) {
  specGroups[specIndex].values.splice(valueIndex, 1)
}

function onSpecChange() {
}

function generateSkuMatrix() {
  const validGroups = specGroups.filter(g => g.values.length > 0)

  if (validGroups.length === 0) {
    skuList.splice(0, skuList.length)
    emitSkuChange()
    return
  }

  generating.value = true

  const existingMap = new Map()
  skuList.forEach(sku => {
    const key = sku.specs.map(s => s.value).join('|')
    existingMap.set(key, { price: sku.price, stock: sku.stock, costPrice: sku.costPrice, skuCode: sku.skuCode })
  })

  const combinations = cartesianProduct(validGroups.map(g => g.values))

  skuList.splice(0, skuList.length)
  combinations.forEach(combo => {
    const specs = combo.map((value, idx) => ({
      name: validGroups[idx].name || ('规格' + (idx + 1)),
      value: value
    }))
    const key = combo.join('|')
    const existing = existingMap.get(key) || {}
    skuList.push({
      specs: specs,
      price: existing.price ?? 0,
      stock: existing.stock ?? 0,
      costPrice: existing.costPrice ?? 0,
      skuCode: existing.skuCode || ''
    })
  })

  generating.value = false
  emitSkuChange()
}

function cartesianProduct(arrays) {
  if (arrays.length === 0) return []
  let result = [[]]
  for (const arr of arrays) {
    const temp = []
    for (const item of arr) {
      for (const prev of result) {
        temp.push([...prev, item])
      }
    }
    result = temp
  }
  return result
}

function emitSkuChange() {
  const specGroupsValid = specGroups.some(g => g.values.length > 0)
  if (specGroupsValid) {
    emit('update:modelValue', skuList.map(s => ({ ...s })))
  }
}

function onSimpleFormChange() {
  if (!hasSpecs.value) {
    emit('update:modelValue', [{
      specs: [],
      price: simplePrice.value,
      stock: simpleStock.value,
      costPrice: simpleCostPrice.value,
      skuCode: ''
    }])
  }
}

function initFromData(skuData, specData) {
  if (specData && specData.length > 0) {
    specGroups.splice(0, specGroups.length)
    specData.forEach(spec => {
      specGroups.push({
        name: spec.name || '',
        values: [...(spec.values || [])],
        inputVisible: false,
        inputValue: ''
      })
    })
    if (skuData && skuData.length > 0) {
      skuList.splice(0, skuList.length)
      skuData.forEach(sku => {
        skuList.push({
          specs: [...(sku.specs || [])],
          price: sku.price ?? 0,
          stock: sku.stock ?? 0,
          costPrice: sku.costPrice ?? 0,
          skuCode: sku.skuCode || ''
        })
      })
    } else {
      generateSkuMatrix()
    }
  } else if (skuData && skuData.length === 1 && (!skuData[0].specs || skuData[0].specs.length === 0)) {
    simplePrice.value = skuData[0].price ?? 0
    simpleStock.value = skuData[0].stock ?? 0
    simpleCostPrice.value = skuData[0].costPrice ?? 0
  }
}

function getSkuData() {
  if (hasSpecs.value) {
    return skuList.map(s => ({ ...s }))
  }
  return [{
    specs: [],
    price: simplePrice.value,
    stock: simpleStock.value,
    costPrice: simpleCostPrice.value,
    skuCode: ''
  }]
}

function getSpecGroupsData() {
  return specGroups.map(g => ({
    name: g.name,
    values: [...g.values]
  }))
}

function reset() {
  specGroups.splice(0, specGroups.length)
  skuList.splice(0, skuList.length)
  simplePrice.value = 0
  simpleStock.value = 0
  simpleCostPrice.value = 0
}

watch(() => props.modelValue, (val) => {
  if (val && val.length > 0 && skuList.length === 0 && specGroups.length === 0) {
  }
}, { deep: true })

defineExpose({
  initFromData,
  getSkuData,
  getSpecGroupsData,
  reset,
  generateSkuMatrix
})
</script>

<style scoped lang="scss">
.sku-editor {
  .spec-section {
    margin-bottom: 16px;
  }

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .empty-hint {
    color: #909399;
    font-size: 13px;
    padding: 8px 0;
  }

  .spec-group {
    margin-bottom: 16px;
    padding: 12px;
    background: #fafafa;
    border-radius: 6px;
    border: 1px solid #ebeef5;

    .spec-group-header {
      margin-bottom: 10px;
    }

    .spec-name-input {
      width: 300px;
    }
  }

  .spec-values {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 8px;

    .spec-tag {
      cursor: default;
    }

    .spec-value-input {
      width: 120px;
    }

    .spec-value-add {
      border-style: dashed;
    }
  }

  .generate-bar {
    margin-top: 12px;
    display: flex;
    align-items: center;
    gap: 12px;

    .sku-count {
      color: #909399;
      font-size: 13px;
    }
  }

  .sku-table-section {
    margin-bottom: 16px;
  }

  .simple-sku-form {
    margin-bottom: 16px;
  }
}

.w-full {
  width: 100%;
}
</style>
