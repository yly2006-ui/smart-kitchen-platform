// src/utils/vant.ts
import { Cascader,DatePicker, Loading, ActionSheet, Empty, Icon, Cell, Popup, Picker, Tabbar, Form, CellGroup, TabbarItem, Button, Toast, Dialog, Field, Badge, Search, Swipe, SwipeItem, Image as VanImage, NavBar, Tab, Tabs, Lazyload, Progress, Uploader, NoticeBar, List, TextEllipsis, BackTop, Notify } from 'vant';
// 在这里写你要全局用的组件
const vantComponents = [
	Cascader,
	DatePicker,
	Loading,
	ActionSheet,
	Empty,
	Form, CellGroup, Popup, Picker,
	Icon,
	Cell,
	Tabbar,
	TabbarItem,
	Button,
	Toast,
	Dialog,
	Field,
	Search, Swipe, SwipeItem, VanImage, NavBar, Tab, Tabs, Lazyload, Progress, Uploader, Badge, NoticeBar, List, TextEllipsis, BackTop, Notify
];

export function registerVant(app : any) {
	vantComponents.forEach(component => {
		app.use(component);
	});
}