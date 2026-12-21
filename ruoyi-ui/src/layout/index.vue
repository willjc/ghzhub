<template>
  <div :class="classObj" class="app-wrapper" :style="{'--current-color': theme}">
    <div v-if="device==='mobile'&&sidebar.opened" class="drawer-bg" @click="handleClickOutside"/>
    <sidebar v-if="!sidebar.hide" class="sidebar-container"/>
    <div :class="{hasTagsView:needTagsView,sidebarHide:sidebar.hide,hasPaymentReminder:paymentReminderEnabled}" class="main-container">
      <div :class="{'fixed-header':fixedHeader}">
        <navbar @setLayout="setLayout"/>
        <tags-view v-if="needTagsView"/>
        <div v-if="paymentReminderEnabled" class="payment-reminder-banner">
          <i class="el-icon-warning-outline"></i>
          <span>{{ paymentReminderContent }}</span>
        </div>
      </div>
      <app-main/>
      <settings ref="settingRef"/>
      <el-dialog
        :visible.sync="paymentReminderDialogVisible"
        title="款项提醒"
        width="420px"
        :show-close="false"
        :close-on-click-modal="false"
        :close-on-press-escape="false"
        append-to-body
      >
        <div style="line-height: 24px; color: #606266; font-size: 14px;">{{ paymentReminderContent }}</div>
        <span slot="footer">
          <el-button type="warning" size="small" @click="paymentReminderDialogVisible = false">我知道了</el-button>
        </span>
      </el-dialog>
    </div>
  </div>
</template>

<script>
import { AppMain, Navbar, Settings, Sidebar, TagsView } from './components'
import ResizeMixin from './mixin/ResizeHandler'
import { mapState } from 'vuex'
import variables from '@/assets/styles/variables.scss'
import { getPaymentReminder } from '@/api/system/paymentReminder'
import { getToken } from '@/utils/auth'

const PAYMENT_REMINDER_SHOWN_KEY = 'payment_reminder_shown_token'

export default {
  name: 'Layout',
  components: {
    AppMain,
    Navbar,
    Settings,
    Sidebar,
    TagsView
  },
  mixins: [ResizeMixin],
  data() {
    return {
      paymentReminderEnabled: false,
      paymentReminderContent: '',
      paymentReminderDialogVisible: false
    }
  },
  computed: {
    ...mapState({
      theme: state => state.settings.theme,
      sideTheme: state => state.settings.sideTheme,
      sidebar: state => state.app.sidebar,
      device: state => state.app.device,
      needTagsView: state => state.settings.tagsView,
      fixedHeader: state => state.settings.fixedHeader
    }),
    classObj() {
      return {
        hideSidebar: !this.sidebar.opened,
        openSidebar: this.sidebar.opened,
        withoutAnimation: this.sidebar.withoutAnimation,
        mobile: this.device === 'mobile'
      }
    },
    variables() {
      return variables
    }
  },
  created() {
    this.loadPaymentReminder()
  },
  methods: {
    handleClickOutside() {
      this.$store.dispatch('app/closeSideBar', { withoutAnimation: false })
    },
    setLayout() {
      this.$refs.settingRef.openSetting()
    },
    loadPaymentReminder() {
      getPaymentReminder().then(res => {
        const reminder = res && res.data
        if (!reminder || !reminder.enabled || !reminder.content) {
          return
        }
        this.paymentReminderEnabled = true
        this.paymentReminderContent = reminder.content
        const token = getToken()
        if (token && sessionStorage.getItem(PAYMENT_REMINDER_SHOWN_KEY) !== token) {
          sessionStorage.setItem(PAYMENT_REMINDER_SHOWN_KEY, token)
          this.paymentReminderDialogVisible = true
        }
      }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
  @import "~@/assets/styles/mixin.scss";
  @import "~@/assets/styles/variables.scss";

  .app-wrapper {
    @include clearfix;
    position: relative;
    height: 100%;
    width: 100%;

    &.mobile.openSidebar {
      position: fixed;
      top: 0;
    }
  }

  .main-container:has(.fixed-header) {
    height: 100vh;
    overflow: hidden;
  }

  .drawer-bg {
    background: #000;
    opacity: 0.3;
    width: 100%;
    top: 0;
    height: 100%;
    position: absolute;
    z-index: 999;
  }

  .fixed-header {
    position: fixed;
    top: 0;
    right: 0;
    z-index: 9;
    width: calc(100% - #{$base-sidebar-width});
    transition: width 0.28s;
  }

  .hideSidebar .fixed-header {
    width: calc(100% - 54px);
  }

  .sidebarHide .fixed-header {
    width: 100%;
  }

  .mobile .fixed-header {
    width: 100%;
  }

  .payment-reminder-banner {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 36px;
    padding: 0 16px;
    background: #fdf6ec;
    border-bottom: 1px solid #f5dab1;
    color: #e6a23c;
    font-size: 14px;
    box-sizing: border-box;

    i {
      margin-right: 6px;
      font-size: 16px;
    }
  }
</style>
