import assert from 'node:assert/strict';
import {subscribeToUpdates} from '../frontend/src/api.js';
import {setTimeout as delay} from 'node:timers/promises';
import {randomUUID} from 'node:crypto';
if (process.argv[2] && !/^[0-9]{1,5}$/.test(process.argv[2])) throw Error('Use a local port number');
const host='http://127.0.0.1:'+(process.argv[2] || '8080');
const fetchHttp=globalThis.fetch;
globalThis.fetch=(path,options)=>fetchHttp(host+path,options);
async function send(method,path,account,body,expected=200){
  const headers={'Content-Type':'application/json'};
  if(account) headers.Authorization='Bearer '+account.token;
  const response=await fetch('/api/'+path,{method,headers,body:JSON.stringify(body),signal:AbortSignal.timeout(10000)});
  console.log(method,path.split('?')[0],response.status);
  assert.equal(response.status,expected);
  if(response.ok) return response.json();
}
const run=randomUUID().slice(0,10);
const password=randomUUID();
const register=(name,role,expected=201)=>send('POST','auth/register',null,{email:name+'-'+run+'@example.com',role,fullName:name,password,organizationName:'Test donor',latitude:21.42,longitude:39.82},expected);
const events=[[],[],[]];
const stops=[];
try{
  await register('public-admin','ADMIN',403);
  const donor=await register('donor','DONOR');
  const session=await send('POST','auth/login',null,{email:'donor-'+run+'@example.com',password});
  assert.equal(session.userId,donor.userId);
  await send('GET','admin/stats',session,undefined,403);
  const driver=await register('driver','VOLUNTEER');
  const recipient=await register('recipient','BENEFICIARY');
  const other=await register('unrelated','BENEFICIARY');
  await send('GET','stream/events',null,undefined,403);
  await Promise.race([Promise.all([driver,recipient,other].map((account,k)=>new Promise(resolve=>{
    stops.push(subscribeToUpdates(account.token,(event,data)=>events[k].push({event,...data}),resolve));
  }))),delay(8000,null,{ref:false}).then(()=>{throw Error('Stream connection timeout')})]);
  const meal={title:'Rice',description:'Lunch',quantity:0,expiresAt:new Date(Date.now()+3600000).toISOString()};
  await send('POST','meals',donor,meal,400);
  const photo=new FormData();
  const pixel=Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=','base64');
  photo.append('file',new Blob([pixel],{type:'image/png'}),'meal.png');
  const upload=await fetch('/api/meals/images',{method:'POST',headers:{Authorization:'Bearer '+donor.token},body:photo});
  assert.equal(upload.status,201);
  meal.imageUrl=(await upload.json()).imageUrl;
  const picture=await fetch(meal.imageUrl,{headers:{Authorization:'Bearer '+driver.token}});
  assert.equal(picture.status,200);
  assert.equal(picture.headers.get('content-type'),'image/png');
  console.log('Authenticated PNG upload and read passed');
  meal.quantity=15;
  await send('POST','meals',donor,meal,201);
  assert.equal((await send('GET','meals/mine',donor)).length,1);
  const list=await send('GET','orders/available',driver);
  const path='orders/'+list[0].id;
  await send('POST',path+'/accept',driver,undefined,400);
  await send('POST',path+'/accept?beneficiaryId='+donor.userId,driver,undefined,400);
  const requests=await Promise.all([0,1].map(()=>fetch('/api/'+path+'/accept?beneficiaryId='+recipient.userId,{
    method:'POST',headers:{Authorization:'Bearer '+driver.token},signal:AbortSignal.timeout(9000)})));
  console.log('Two reservations of one order',requests.map(r=>r.status));
  assert.equal(requests.filter(r=>r.status===200).length,1);
  assert.ok(requests.some(r=>[409,400].includes(r.status)));
  const reserved=await requests.find(r=>r.status===200).json();
  assert.equal(reserved.status,'RESERVED');
  await send('POST',path+'/cancel',other,undefined,403);
  await send('GET','orders/available',other,undefined,403);
  assert.equal((await send('POST',path+'/pickup',driver)).status,'IN_DELIVERY');
  await send('POST',path+'/cancel',driver,undefined,400);
  assert.equal((await send('POST',path+'/deliver',driver)).status,'DELIVERED');
  assert.deepEqual(await send('GET','orders',other),[]);
  for(const account of [driver,recipient,donor]) {
    const own=await send('GET','orders',account);
    assert.equal(own.length,1);
    assert.equal(own[0].status,'DELIVERED');
    assert(!JSON.stringify(own).includes('passwordHash'));
  }
  for(let i=0;i<60 && (events[0].length<4||events[1].length<3);i++)await delay(100);
  await delay(300);
  assert((await send('GET','notifications',driver)).length===1);
  console.log('Event counts by account',events.map(list=>list.length));
  assert.equal(events[0].length,4);
  assert.equal(events[1].length,3);
  assert.equal(events[2].length,0);
  assert(events[1].some(e=>e.newStatus==='DELIVERED'));
  assert(!JSON.stringify(events).includes('@example.com'));
  console.log('PostgreSQL workflow and private SSE checks passed.');
}finally{stops.forEach(stop=>stop());}

