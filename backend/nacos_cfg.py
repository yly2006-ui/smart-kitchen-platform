import urllib.request, json, sys
data = 'username=371&password=123456'.encode()
req = urllib.request.Request('http://127.0.0.1:8848/nacos/v1/auth/login', data=data)
resp = urllib.request.urlopen(req)
token = json.loads(resp.read())['accessToken']
url = 'http://127.0.0.1:8848/nacos/v2/cs/config?dataId=ruoyi-gateway-dev.yml&group=DEFAULT_GROUP&tenant=e17db4cd-3071-4636-b364-1d81cb869f7f&accessToken=' + token
req = urllib.request.Request(url)
resp = urllib.request.urlopen(req)
print(resp.read().decode())
