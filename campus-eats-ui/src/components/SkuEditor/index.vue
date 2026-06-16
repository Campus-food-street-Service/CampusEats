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
          >
            <template #append>
              <el-button :icon="DeleteBtn" @click="removeSpecGroup(gIdx)" />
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
          width="120"
        >
          <template #default="{ row }">
            {{ row.specs[sIdx]?.value || '-' }}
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
            />
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <div v-if="!hasSpecs" class="simple-sku-form">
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
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-card>
    </div>
  </div>
</template>

<script setup name="SkuEditor">
import { ref, reactive, computed, nextTick } from 'vue'
import { Plus, Delete as DeleteBtn, Grid } from '@element-plus/icons-vue'

const specValueInputRef = ref([])

const specGroups = reactive([])
const skuList = reactive([])
const generating = ref(false)

const simplePrice = ref(0)
const simpleStock = ref(0)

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

function generateSkuMatrix() {
  const validGroups = specGroups.filter(g => g.values.length > 0)

  if (validGroups.length === 0) {
    skuList.splice(0, skuList.length)
    return
  }

  generating.value = true

  const existingMap = new Map()
  skuList.forEach(sku => {
    const key = sku.specs.map(s => s.value).join('|')
    existingMap.set(key, { price: sku.price, stock: sku.stock })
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
      stock: existing.stock ?? 0
    })
  })

  generating.value = false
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

function initFromServerData(skuData, specData) {
  specGroups.splice(0, specGroups.length)
  skuList.splice(0, skuList.length)

  if (specData && specData.length > 0) {
    specData.forEach(spec => {
      const values = extractSpecValuesFromSkus(skuData, spec.name)
      specGroups.push({
        name: spec.name || '',
        values: values,
        inputVisible: false,
        inputValue: ''
      })
    })

    if (skuData && skuData.length > 0) {
      skuData.forEach(sku => {
        const specs = parseSpecValues(sku.specValues)
        skuList.push({
          specs: specs,
          price: sku.price ?? 0,
          stock: sku.stock ?? 0
        })
      })
    }
  }
}

function extractSpecValuesFromSkus(skuData, specName) {
  const values = new Set()
  if (skuData) {
    skuData.forEach(sku => {
      const specs = parseSpecValues(sku.specValues)
      const found = specs.find(s => s.name === specName)
      if (found) {
        values.add(found.value)
      }
    })
  }
  return Array.from(values)
}

function parseSpecValues(specValuesStr) {
  if (!specValuesStr) return []
  if (specValuesStr === '默认') return []

  try {
    const parsed = JSON.parse(specValuesStr)
    return Object.entries(parsed).map(([name, value]) => ({ name, value }))
  } catch (e) {
    return [{ name: '规格', value: specValuesStr }]
  }
}

function initSimpleSku(skuData) {
  specGroups.splice(0, specGroups.length)
  skuList.splice(0, skuList.length)
  simplePrice.value = skuData.price ?? 0
  simpleStock.value = skuData.stock ?? 0
}

function getSkuData() {
  if (hasSpecs.value) {
    return skuList.map(s => ({
      specs: s.specs,
      price: s.price,
      stock: s.stock
    }))
  }
  return [{
    specs: [],
    price: simplePrice.value,
    stock: simpleStock.value
  }]
}

function getSpecGroupsData() {
  if (!hasSpecs.value) return []
  return specGroups
    .filter(g => g.values.length > 0)
    .map(g => ({
      name: g.name,
      values: [...g.values]
    }))
}

function reset() {
  specGroups.splice(0, specGroups.length)
  skuList.splice(0, skuList.length)
  simplePrice.value = 0
  simpleStock.value = 0
}

defineExpose({
  initFromServerData,
  initSimpleSku,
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
