// src/utils/sse.ts
export function createSSE(url : string, options : {
	method ?: string;
	headers ?: Record<string, string>;
	body ?: any;
	token ?: string;
	signal ?: AbortSignal;
	onMessage : (content : string) => void;
	onEnd ?: () => void;
	onError ?: (err : any) => void;
}) {
	const {
		method = 'POST',
		headers = {},
		body,
		token,
		signal,
		onMessage,
		onEnd,
		onError
	} = options;

	// 合并请求头：统一携带 Token
	const mergeHeaders : Record<string, string> = {
		'Content-Type': 'application/json',
		// 方式1：后端要求 Authorization 格式（主流）
		...(token ? { Authorization: `Bearer ${token}` } : {}),
		// 方式2：后端自定义 token 头（二选一，和后端约定）
		// ...(token ? { token } : {}),
		...headers
	};

	fetch(url, {
		method,
		headers: mergeHeaders,
		body: body ? JSON.stringify(body) : undefined,
		signal
	})
		.then(response => {
			if (!response.ok) throw new Error('请求失败');
			const reader = response.body?.getReader();
			const decoder = new TextDecoder('utf-8');
			let buffer = '';

			const read = () => {
				reader?.read().then(({ done, value }) => {
					if (done) {
						onEnd?.();
						return;
					}
					// 二进制流转文本
					buffer += decoder.decode(value, { stream: true });
					const lines = buffer.split('\n');
					buffer = lines.pop() || '';

					// 解析 SSE 格式 data:xxx
					for (const line of lines) {
						if (line.startsWith('data:')) {
							try {
								const dataStr = line.replace(/^data:\s*/, '').trim();
								if (!dataStr) continue;
								const data = JSON.parse(dataStr);
								// 逐段赋值，实现流式输出
								if (data.content) onMessage(data.content);
							} catch (e) {
								console.warn('解析失败:', line);
							}
						}
					}
					read();
				}).catch(err => onError?.(err));
			};
			read();
		})
		.catch(err => onError?.(err));
}