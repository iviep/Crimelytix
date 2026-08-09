
const API = {
  base: (function(){
    // if frontend is served from same origin as backend it's fine; otherwise set to http://localhost:8080
    if (location.port && location.port !== "8080") return "http://localhost:8080";
    return "";
  })(),
  async post(path, body, token){
    const headers = {'Content-Type':'application/json'};
    if (token) headers['Authorization'] = 'Bearer '+token;
    const res = await fetch(this.base + path, {method:'POST', headers, body: JSON.stringify(body)});
    const json = await res.json();
    return {ok: res.ok, status: res.status, body: json};
  },
  async get(path, token){
    const headers = token ? {Authorization: 'Bearer '+token} : {};
    const res = await fetch(this.base + path, {headers});
    const json = await res.json();
    return {ok: res.ok, status: res.status, body: json};
  },
  async put(path, token){
    const headers = {Authorization: 'Bearer '+token};
    const res = await fetch(this.base + path, {method:'PUT', headers});
    const json = await res.json().catch(()=>({}));
    return {ok: res.ok, status: res.status, body: json};
  }
};
