<template>
  <div class="app-container home">
    <el-row :gutter="30" style="margin-bottom: 20px">
      <el-col :sm="24" :lg="12" style="padding-left: 20px">
        <h2>智团电商运营平台</h2>
        <p class="intro">
          智团系统是一款“开箱即用”的轻量级电商运营平台，围绕商品、订单、用户三大核心模块构建完整交易闭环。商品中心支持多级分类、规格套餐与库存预警，一键上下架；订单中心覆盖“生成-支付-发货-收货-售后”全链路，配适多种支付方式和物流接口，状态实时回写；用户中心集中管理会员信息、收货地址与权限角色，支持批量导入、积分标签与营销分组。
        </p>
        <p class="intro">
          系统采用SpringBoot+Vue前后端分离架构，内置代码生成器与字典配置，30分钟完成模块扩展；接口级权限、乐观锁、分布式ID保障高并发安全。智团让中小企业零门槛拥有专业线上商城，快速实现数字化销售。
        </p>
        <p>
          <b>当前版本:</b> <span>v{{ version }}</span>
          <el-tag type="success" style="margin-left: 10px">轻量级电商运营平台</el-tag>
        </p>
        <p style="margin-top: 15px">
          <el-button
            type="primary"
            size="mini"
            icon="el-icon-s-shop"
            plain
            @click="goTarget('https://gitee.com/y_project/RuoYi-Vue')"
          >产品文档</el-button
          >
          <el-button
            size="mini"
            icon="el-icon-s-data"
            plain
            @click="goTarget('http://ruoyi.vip')"
          >快速上手</el-button
          >
        </p>
      </el-col>

      <el-col :sm="24" :lg="12" style="padding-left: 20px; padding-right: 20px">
        <h2 style="margin-bottom: 15px">核心技术与能力</h2>
        <el-row :gutter="15">
          <el-col :span="8">
            <div class="tech-card">
              <h4>后端技术</h4>
              <ul>
                <li>SpringBoot</li>
                <li>Spring Security</li>
                <li>JWT</li>
                <li>MyBatis</li>
                <li>分布式ID</li>
                <li>乐观锁</li>
              </ul>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="tech-card">
              <h4>前端技术</h4>
              <ul>
                <li>Vue</li>
                <li>Vuex</li>
                <li>Element-ui</li>
                <li>Axios</li>
                <li>Sass</li>
                <li>代码生成器</li>
              </ul>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="tech-card">
              <h4>核心能力</h4>
              <ul>
                <li>商品管理</li>
                <li>订单全链路</li>
                <li>用户会员体系</li>
                <li>库存预警</li>
                <li>支付/物流对接</li>
                <li>高并发安全</li>
              </ul>
            </div>
          </el-col>
        </el-row>
      </el-col>
    </el-row>

    <el-divider content-position="left">产品核心</el-divider>

    <el-row :gutter="30" style="padding: 0 20px">
      <!-- 调整列宽，填充删除产品优势后的空白 -->
      <el-col :xs="24" :sm="12" style="margin-bottom: 20px">
        <el-card class="content-card">
          <div slot="header" class="card-header">
            <i class="el-icon-s-promotion"></i> 产品介绍
          </div>
          <div class="card-body">
            <p>
              <b>官网：</b><el-link href="http://www.zhituan.vip" target="_blank">http://www.zhituan.vip</el-link>
            </p>
            <p>
              <b>技术支持：</b>智团技术团队
            </p>
            <p>
              <b>商务咨询：</b>contact@zhituan.vip
            </p>
            <p>
              <b>适用场景：</b>中小企业线上商城、数字化销售体系搭建
            </p>
            <p style="margin-top: 10px">
              <b>部署方式：</b>私有化部署/云服务器部署/容器化部署
            </p>
            <p>
              <b>维护保障：</b>7×12小时技术支持，季度版本更新
            </p>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" style="margin-bottom: 20px">
        <el-card class="content-card">
          <div slot="header" class="card-header">
            <i class="el-icon-menu"></i> 核心功能
          </div>
          <el-collapse accordion style="margin: 0">
            <el-collapse-item title="商品中心" border="false">
              <ol>
                <li>多级商品分类管理</li>
                <li>商品规格/套餐配置</li>
                <li>库存预警与一键上下架</li>
                <li>商品标签与营销属性</li>
                <li>批量导入/导出商品数据</li>
              </ol>
            </el-collapse-item>
            <el-collapse-item title="订单中心" border="false">
              <ol>
                <li>订单全生命周期管理</li>
                <li>多支付方式适配</li>
                <li>物流接口对接与状态回写</li>
                <li>订单售后/退款处理</li>
                <li>订单数据统计与报表</li>
              </ol>
            </el-collapse-item>
            <el-collapse-item title="用户中心" border="false">
              <ol>
                <li>会员信息集中管理</li>
                <li>多地址管理</li>
                <li>权限角色配置</li>
                <li>会员积分/标签体系</li>
                <li>用户数据批量操作</li>
              </ol>
            </el-collapse-item>
          </el-collapse>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
export default {
  name: "Index",
  data() {
    return {
      version: "3.9.1"
    }
  },
  methods: {
    goTarget(href) {
      window.open(href, "_blank")
    }
  }
}
</script>

<style scoped lang="scss">
.home {
  font-family: "open sans", "Helvetica Neue", Helvetica, Arial, sans-serif;
  font-size: 14px;
  color: #676a6c;
  padding-bottom: 30px;

  // 介绍文本样式
  .intro {
    line-height: 1.7;
    margin: 12px 0;
    text-align: justify;
  }

  // 标题样式
  h2 {
    margin: 0 0 15px 0;
    font-size: 24px;
    font-weight: 500;
    color: #2f4050;
  }

  h4 {
    margin: 0 0 10px 0;
    font-size: 16px;
    color: #1ab394;
  }

  // 技术卡片样式
  .tech-card {
    background: #f8f9fa;
    padding: 15px;
    border-radius: 6px;
    height: 100%;

    ul {
      padding: 0;
      margin: 0;
      list-style: none;

      li {
        padding: 4px 0;
        color: #666;
        font-size: 13px;
      }
    }
  }

  // 内容卡片样式
  .content-card {
    height: 100%;

    .card-header {
      font-weight: 500;
      color: #2f4050;
      font-size: 15px;

      i {
        margin-right: 8px;
        color: #1ab394;
      }
    }

    .card-body {
      padding: 10px 0;

      p {
        margin: 8px 0;
        line-height: 1.6;
      }
    }
  }

  // 折叠面板样式
  ::v-deep .el-collapse {
    --el-collapse-border-color: transparent;

    .el-collapse-item__header {
      padding: 8px 0;
      font-size: 14px;
      color: #2f4050;
    }

    .el-collapse-item__content {
      padding: 8px 0;

      ol {
        margin: 0;
        padding-left: 20px;
        font-size: 13px;
        line-height: 1.6;

        li {
          margin: 4px 0;
        }
      }
    }
  }

  // 分割线样式
  ::v-deep .el-divider {
    margin: 15px 0 25px 0;

    .el-divider__text {
      font-size: 16px;
      color: #2f4050;
      font-weight: 500;
    }
  }
}
</style>
