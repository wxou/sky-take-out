import navBar from '../common/Navbar/navbar.vue'
import {
		// FreshGo相关的接口
		userLogin,
		getCategoryList,
		dishListByCategoryId,
		// 添加商品
		// 查询组合装列表的接口
		querySetmeaList,
		// 获取购物车集合
		getShoppingCartList,
		// 新的购物车添加逻辑接口
		newAddShoppingCartAdd,
		// 新的购物车减少接口
		newShoppingCartSub,
		// 清空购物车
		delShoppingCart,
		// 此接口为首页查询组合装详情展示的接口
		querySetmealDishById
	} from '../api/api.js'
import {mapState, mapMutations} from 'vuex'
import { baseUrl } from '../../utils/env'
export default {
	data () {
		return {
			title: 'Hello',
			// 去结算部分
			openOrderCartList: false,
			// 存放左侧滚动区域商品分类数组
			typeListData: [],
			dishListData: [],
			// 存放右侧对应商品每个菜名称的数组
			dishListItems: [],
			dishDetailes: {},
			openDetailPop: false,
			openMoreNormPop: false,
			moreNormDataes: null,
			tableInfo:null,
			moreNormDishdata:null,
			moreNormdata:null,
			// 组合装中查询到的商品名称
			dishMealData:null,
			openTablePeoPleNumber: 1,
			orderData: 0,
			// 选中左侧商品的索引
			typeIndex: 0,
			// 控制商品详情显示
			openTablePop: false,
			// 规格有关的数组
			flavorDataes: [],
			// 加入购物车数量
			orderDishNumber: 0,
			// 商品金额
			orderDishPrice: 0,
			params: {
				shopId: 'f3deb',
				storeId: '1282344676983062530',
				tableId: '1282346960773238786'
			 },
			 // 添加一个右侧number更新以后重新刷新接口的id --- 这个id来自左侧商品分类的id
			 rightIdAndType: {}
		}
	},
	computed: {
		// 购物车信息列表
		orderListDataes: function () {
			return this.orderListData()
			// return this.orderListData().dishList
		},
		loaddingSt: function () {
			return this.lodding()
		},
		orderAndUserInfo: function () {
			let orderData = []
			Array.isArray(this.orderListDataes) && this.orderListDataes.forEach((n,i) => {
				let userData = {}
				userData.nickName = n.name ?? ''
				userData.avatarUrl = n.image ?? ''
				userData.dishList = [n]
				const num = orderData.findIndex(o => o.nickName == userData.nickName)
				if (num != -1) {
					orderData[num].dishList.push(n)
				} else {
					orderData.push(userData)
				}
			})
			return orderData
		},
		ht: function () {
			return uni.getMenuButtonBoundingClientRect().top + uni.getMenuButtonBoundingClientRect().height + 7
		}
	},
	components: { navBar },
	onLoad (options) {
		uni.onNetworkStatusChange(function(res) {
			if (res.isConnected == false) {
				uni.navigateTo({url: '/pages/nonet/index'})
			}
		})
		this.token() ? this.init() : this.getData()
	},
	onShow () {
		this.token() && this.init()
	},
	methods: {
		...mapMutations(['setShopInfo', 'initdishListMut', 'setStoreInfo', 'setBaseUserInfo', 'setLodding', 'setToken']),
		...mapState(['shopInfo', 'orderListData', 'baseUserInfo', 'lodding', 'token']),
		loginSync () {
			return new Promise((resolve, reject) => {
				uni.login({
					provider: 'weixin',
					success: (loginRes) => {
						if (loginRes.errMsg === 'login:ok') {
							resolve(loginRes.code)
						} else {
							reject(new Error(loginRes.errMsg || '微信登录失败'))
						}
					},
					fail: reject
				})
			})
		},
		async getData () {
			const res = wx.getMenuButtonBoundingClientRect()
			this.selectHeight = res.height
			try {
				const code = await this.loginSync()
				const result = await userLogin({ code })
				if (result.code !== 1 || !result.data || !result.data.token) {
					throw new Error(result.msg || '登录失败')
				}
				this.setToken(result.data.token)
				this.init()
			} catch (error) {
				uni.showToast({
					title: error.message || '登录失败',
					icon: 'none'
				})
			}
		},

		async init () {
			// 获取商品和组合装分类接口
			getCategoryList().then(res => {
				if (res && res.code === 1) {
					this.typeListData = [ ...res.data ]
					if (res.data.length > 0){
						this.getDishListDataes(res.data[this.typeIndex || 0])
					}
				}
			})
			// 调用一次购物车集合---初始化
			this.getTableOrderDishListes()
		},
		// 以下开桌流程为历史页面结构占位，当前 FreshGo 不启用桌台会话。
		// async openTableHandle () {
		// 	openTable({tableId: this.params.tableId, seatNumber: this.openTablePeoPleNumber}).then(res => {
		// 		this.openTablePop = false
		// 		this.getTableOrderDishListes()
		// 		this.computOrderInfo()
		// 	}).catch(err => {
		// 	})
		// },
		// 获取商品列表
		async getDishListDataes (params, index) {
      console.log('=-=-=-=-=-=-=getDishListDataes-=-params=-',params)
			this.rightIdAndType = {}
			this.rightIdAndType = {
				id: params.id,
				type: params.type
			}
			const param = {categoryId: params.id,type: params.type, page: 1, pageSize: 1000,status:1}
			if (params.type === 1) {
				await dishListByCategoryId(param).then(res => {
					if (res && res.code === 1) {
						// 添加一个字段去实时更新加入购物车number数量 ----- newCardNumber
						this.dishListData = res.data && res.data.map((obj) => ({ ...obj, type: 1, newCardNumber: 0 }))
					}
				}).catch(err => {
				})
			} else {
				await querySetmeaList(param).then(success => {
					if (success && success.code === 1) {
						// dishListItems被转换数组---原始this.dishListData
						this.dishListData = success.data && success.data.map((obj) => ({ ...obj, type: 2, newCardNumber: 0 }))
					}
				}).catch(err => {
				})
			}
			this.typeIndex = index
			this.setOrderNum()
		},
		// 重新拼装image
		getNewImage (image) {
			return `${baseUrl}/common/download?name=${image}`
		},
		// 获取购物车订单列表
		async getTableOrderDishListes () {
			// 调用获取购物车集合接口
			await getShoppingCartList({}).then(res => {
				if (res.code === 1) {
					this.initdishListMut(res.data)
					this.computOrderInfo()
				}
			}).catch(err => {
			})
		},
		// 去订单页面
		goOrder () {
			uni.navigateTo({url: '/pages/order/index'})
		},
		// 添加商品 - 添加商品
		async addDishAction (item, form) {
      console.log('this.flavorDataes',this.flavorDataes)
      // 规格
      if(this.openMoreNormPop && (!this.flavorDataes || this.flavorDataes.length<=0) ){
        uni.showToast({
          title: '请选择规格',
          icon: 'none',
        })
        return false
      }
      console.log('-=-=-=addDishAction-=-=-')
			// 实时更新obj.newCardNumber新添加的字段----加入购物车数量number
			// item.newCardNumber++
			if(this.orderListDataes && !this.orderListDataes.some(n => n.id == item.productId) && this.flavorDataes.length > 0) {
				item.flavorRemark = JSON.stringify(this.flavorDataes)
			}
			// const wxUserInfo = this.baseUserInfo()
			// 有sort字段是商品
			let params = {
				amount: item.price,
				productSpecification: this.flavorDataes.join(','),
				number: 1 || item.dishNumber,
				name: item.name,
				image: item.image
			}
			if (item.type === 1 || item.productId !== null) {
				params = {
					...params,
					productId: form === '购物车' ? item.productId : item.id
				}
			} else {
				params = {
					...params,
					productBundleId: form === '购物车' ? item.productBundleId : item.id
				}
			}
			newAddShoppingCartAdd(params).then(res => {
				if (res.code === 1) {
					// this.computOrderInfo()
					// this.setOrderNum()
					// 商品详情弹框隐藏---暂时这么处理，去更新购物车状态
					this.openDetailPop = false
					this.openMoreNormPop = false
					// 调用一次购物车集合---初始化
					this.getTableOrderDishListes()
					// 重新调取刷新右侧具体商品列表
					this.getDishListDataes(this.rightIdAndType)
				}
			}).catch(err => {
			})
		},
		// 减少商品 - 添加商品
		async redDishAction (item, form) {
			// 实时更新obj.newCardNumber新添加的字段----加入购物车数量number
			// if (item.newCardNumber === 0) {
			// 	item.newCardNumber = 0
			// } else {
			// 	item.newCardNumber--
			// }
			let params = {}
			if (item.type === 1 || item.productId !== null) {
				params = {
					...params,
					productId: form === '购物车' ? item.productId : item.id
				}
			} else {
				params = {
					...params,
					productBundleId: form === '购物车' ? item.productBundleId : item.id
				}
			}
			await newShoppingCartSub(params).then(res => {
				if (res.code === 1) {
					// this.computOrderInfo()
					// this.setOrderNum()
					// 调用一次购物车集合---初始化
					this.getTableOrderDishListes()
					// 重新调取刷新右侧具体商品列表
					this.getDishListDataes(this.rightIdAndType)
				}
			}).catch(err => {
			})
		},
		// 清空购物车
		clearCardOrder () {
			delShoppingCart().then(res => {
				// this.computOrderInfo()
				// this.setOrderNum()
				this.openOrderCartList = false
				// 调用一次购物车集合---初始化
				this.getTableOrderDishListes()
				// 重新调取刷新右侧具体商品列表
				this.getDishListDataes(this.rightIdAndType)
			}).catch(err => {
			})
		},
		// 打开商品牌详情
		openDetailHandle (item) {
			this.dishDetailes = item
			if (item.type === 2) {
				querySetmealDishById({ id: item.id }).then(res => {
					console.log(res)
					if (res.code === 1) {
						this.openDetailPop = true
						this.dishMealData = res.data
					}
				}).catch(err => {
				})
				// 老接口
				// getDishDetail({productBundleId:item.productId}).then(res => {
				// 	this.openDetailPop = true
				// 	this.dishMealData= res.data
				// }).catch(err => {
				// })
			} else {
				this.openDetailPop = true
			}
		},
		// 多规格数据处理
		moreNormDataesHandle (item) {
      this.flavorDataes.splice(0)
			this.moreNormDishdata = item
			this.openMoreNormPop = true
			this.moreNormdata = item.specifications.map(obj => ({ ...obj, value: JSON.parse(obj.value) }))
      this.moreNormdata.forEach((item)=>{
        if(item.value && item.value.length>0){
          this.flavorDataes.push(item.value[0])
        }
      })
      // this.moreNormdata = item.specifications === null ? [] : item.specifications
			// getMoreNorm({productId: item.productId}).then(res => {
			// 	this.openMoreNormPop = true
			// 	this.moreNormdata = res.data
			// }).catch(err => {
			// })
		},
		// 选规格 处理一行只能选择一种
		checkMoreNormPop (obj, item) {
			let ind
			let findst = obj.some(n => {
				ind = this.flavorDataes.findIndex(o => o == n)
				return ind != -1
			})
			const num = this.flavorDataes.findIndex(it => it == item)
			if (num == -1 && !findst){
				this.flavorDataes.push(item)
			} else if(findst) {
				this.flavorDataes.splice(ind, 1)
				this.flavorDataes.push(item)
			} else {
				this.flavorDataes.splice(num, 1)
			}
		},
		// 关闭选规格弹窗
		closeMoreNorm (moreNormDishdata) {
			this.flavorDataes.splice(0, this.flavorDataes.length)
			this.openMoreNormPop = false
		},
		// // 设置开桌人数
		// setOpenTableNumber (st) {
		// 	if (st == 'add') {
		// 		this.openTablePeoPleNumber+=1
		// 	} else {
		// 		this.openTablePeoPleNumber =  this.openTablePeoPleNumber > 1 ? this.openTablePeoPleNumber-1 : 1
		// 	}
		// },
		// 订单里和总订单价格计算
		computOrderInfo () {
			let oriData = this.orderListDataes
			this.orderDishNumber = this.orderDishPrice = 0
			oriData.map((n, i) => {
				this.orderDishNumber += n.number
				// this.orderDishPrice += n.number * n.price
				this.orderDishPrice += n.number * n.amount
			})
		},
		// 处理点餐数量 - 更新商品已点餐数量
		setOrderNum () {
			let ODate = this.dishListData
			let CData = this.orderListDataes
			ODate && ODate.map((obj, index) => {
				obj.dishNumber = 0
				CData && CData.forEach((tg, ind) => {
					if (obj.id === tg.productId) {
						obj.dishNumber = tg.number
						// 对新添加的实时更新newCardNumber字段进行赋值
						// obj.newCardNumber = tg.number
					}
				})
			})

			// this.dishListData && this.dishListData.map((obj, index) => {
			// 	obj.dishNumber = 0
			// 	this.orderListDataes && this.orderListDataes.forEach((tg, ind) => {
			// 		if (obj.id === tg.productId) {
			// 			obj.dishNumber = tg.number
			// 		}
			// 	})
			// })
			if (this.dishListItems.length == 0) {
				this.dishListItems = ODate
			} else {
				this.dishListItems.splice(0, this.dishListItems.length, ...ODate)
			}
      console.log('-=-=-=-setOrderNum-=-=',this.dishListItems)
		},
	}
}
