'use strict';
const $=id=>document.getElementById(id), modal=$('modal');
const classes=[
  ['Guerreiro',70,5,17,'Força','A maior defesa da arena.'],
  ['Mago',60,3,22,'Poder mágico','Alto dano desde o primeiro turno.'],
  ['Arqueiro',66,4,18,'Precisão','Ganha 3 de dano por nível.'],
  ['Bárbaro',80,3,17,'Fúria','Dano dobrado abaixo da metade da vida.']
];
let audio, sound=true, state, choice=0, locked=false, record=0;
try{record=Number(localStorage.getItem('aram.record'))||0}catch{}
function save(){
  if(state && state.kills>record){
    record=state.kills;
    try{localStorage.setItem('aram.record',record)}catch{}
  }
  $('best').textContent=record+(record===1?' abate':' abates');
}
save();
function note(hz,duration=.14,end=hz,type='triangle'){
  if(!sound||!window.AudioContext)return;
  audio??=new AudioContext();
  const osc=audio.createOscillator(),gain=audio.createGain(),time=audio.currentTime;
  osc.type=type;osc.frequency.value=hz;osc.frequency.exponentialRampToValueAtTime(end,time+duration);
  gain.gain.value=.11;gain.gain.exponentialRampToValueAtTime(.0001,time+duration);
  osc.connect(gain).connect(audio.destination);osc.start();osc.stop(time+duration);
}
$('sound').innerHTML=icon('on');
function toggleAudio(){sound=!sound;$('sound').innerHTML=icon(sound?'on':'off');$('sound').setAttribute('aria-pressed',sound)}
document.addEventListener('click',e=>{if(e.target.closest('button'))note(470,.1,800)});
async function fullscreen(){
  try{if(document.fullscreenElement)await document.exitFullscreen();else await document.documentElement.requestFullscreen()}
  catch{$('full').hidden=true}
}
if(!document.fullscreenEnabled)$('full').hidden=true;
function show(title,html,close=true){
  modal.innerHTML=(close?'<button class="close" aria-label="Fechar" onclick="modal.close()">×</button>':'')+'<h2>'+title+'</h2>'+html;
  if(!modal.open)modal.showModal();
}
modal.oncancel=e=>{if(state)e.preventDefault()};
function guide(){
  show('Como jogar',`<article><p><b>1 • Escolha sua classe.</b> Todos começam no nível 1 com atributo 5. Sobreviva ao maior número de ondas possível.</p>
  <p><b>2 • Selecione um inimigo</b> com o mouse ou as teclas 1, 2 e 3. Clique em Atacar ou pressione espaço. Cada sobrevivente contra-ataca.</p>
  <p><b>3 • Seu D20.</b> De 1 a 5, você erra. De 6 a 9, o dano vale 1,2×. De 10 a 19, vale 1,5×. Um 20 elimina o alvo.</p>
  <p><b>D20 inimigo.</b> De 1 a 7, o inimigo erra. De 8 a 19, causa 85% do dano base. No 20, causa 145%. Nos golpes comuns, a defesa é descontada após o arredondamento, com dano mínimo de 1.</p>
  <p><b>4 • Cada abate rende uma moeda.</b> Abra a Loja no seu turno ou entre ondas. Comprar não gasta o turno. A cada cinco abates, você e os inimigos evoluem. Uma poção custa 2 moedas e restaura até metade da vida máxima.</p>
  <p><b>Fugir</b> abre a loja e encerra a onda sem prêmio extra. A próxima vem um nível mais fraca, até o mínimo de 1.</p></article>`);
}
function about(){
  show('Sobre o ARAM',`<b>SENAI Petrópolis • Desenvolvimento de Sistemas</b>
  <p>Projeto final da UC1 de Lógica de Programação.</p><p>Na versão original em Java, o jogador enfrenta ondas de inimigos pelo console. As classes demonstram herança e sobrescrita de métodos. O combate usa arrays, laços de repetição e entrada de dados.</p><p>Esta edição recria as regras no navegador com HTML, CSS e JavaScript.</p>
  <b>Alunos</b><p>Felipe Cordeiro • Henrique Christ<br>Igor Santana • Yago Pinto</p><b>Professor</b><p>Paulo Eduardo Santos</p>`);
}
async function choose(){
  await ready;
  show('Escolha sua classe',`<div id="setup"><label for="name">Nome do personagem</label>
  <input maxlength="16" id="name" placeholder="Use o nome da classe ou digite o seu" autocomplete="off">
  <div class="choices">${classes.map(([name],i)=>`<button type="button" onclick="pick(${i})"><img class="pose${i}" src="${sprites[i]}" alt="">${name}</button>`).join('')}</div>
  <div id="stats"></div><div class="row"><button type="button" id="enterArena" class="gold">Entrar na arena</button></div></div>`);
  pick(choice);
  // A prévia pode bloquear envios de formulário, mesmo com preventDefault.
  $('enterArena').addEventListener('click',start);
  $('name').addEventListener('keydown',e=>{
    if(e.key==='Enter' && !e.isComposing && !e.repeat){
      e.preventDefault();
      start();
    }
  });
}
function pick(i){
  choice=i;
  document.querySelectorAll('.choices button').forEach((el,j)=>{el.classList.toggle('chosen',i===j);el.setAttribute('aria-pressed',i===j)});
  const [,hp,def,dmg,attr,desc]=classes[i];
  $('stats').innerHTML=`<b>Vida ${hp} · Defesa ${def} · Dano ${dmg} · ${attr} 5</b><br>${desc}`;
}
function start(){
  if(state)return;
  const [name,hp,def]=classes[choice];
  state={hero:{name:$('name').value.trim()||name,hp,max:hp,def,level:1,img:choice},wave:0,coins:0,kills:0,wins:0,turns:0,flees:0,level:1};
  modal.close();document.body.className='play';$('arena').hidden=false;
  nextWave();
}
function nextWave(){
  const s=state,hp=30+10*s.level;
  s.wave++;s.target=0;
  s.foes=['Goblin','Espectro','Tirano'].map((name,i)=>({name,hp,max:hp,def:1+s.level,level:s.level,str:4,img:i+4}));
  $('stage').innerHTML=[s.hero,...s.foes].map((u,i)=>`<button class="unit ${i?'':'hero'}" id="u${i}" ${i?'onclick="target('+(i-1)+')"':'disabled'}><div class="tag"></div><img class="pose${u.img}" alt="" src="${sprites[u.img]}"></button>`).join('');
  draw();say('Escolha um alvo e ataque!');
  [330,440,660].forEach((f,i)=>setTimeout(()=>note(f,.4),i*90));
  $('stage').animate([{opacity:0,transform:'translateY(-24px)'},{opacity:1,transform:'none'}],420);
}
function say(msg){$('message').textContent=msg}
function target(i){if(!locked&&state.foes[i]?.hp){state.target=i;draw();say('Alvo • '+state.foes[i].name)}}
function draw(){
  const s=state;
  $('store').classList.toggle('available',s.coins>=2&&s.hero.hp<s.hero.max);
  $('wave').textContent='ONDA '+s.wave;
  $('score').textContent=s.kills+' abates · '+s.coins+' moedas';
  [s.hero,...s.foes].forEach((u,i)=>{
    const el=$('u'+i),tag=el.firstChild;
    el.style.left=(innerHeight>=innerWidth?[1,29,53,77]:[9,41,59,77])[i]+'%';
    el.classList.toggle('selected',i===s.target+1);
    el.classList.toggle('dead',!u.hp);
    el.disabled=!i||locked||!u.hp;
    tag.textContent=u.name+' · '+u.level;
    tag.insertAdjacentHTML('beforeend',`<meter min="0" max="${u.max}" value="${u.hp}"></meter>${u.hp}/${u.max}`);
    el.setAttribute('aria-label',u.name+' nível '+u.level+' vida '+u.hp);
  });
  document.querySelectorAll('#controls button').forEach(el=>el.disabled=locked);
}
window.addEventListener('resize',()=>{if(state)draw()});
const wait=ms=>new Promise(resolve=>setTimeout(resolve,ms));
function burst(x,y,color,count){
  for(let i=0;i<count;i++){
    const part=document.createElement('div'),angle=Math.random()*6.28,r=35+Math.random()*130;
    part.style.cssText=`position:fixed;pointer-events:none;left:${x}px;top:${y}px;width:6px;height:6px;background:${color};box-shadow:0 0 10px ${color}`;
    $('stage').append(part);
    part.animate([{transform:'none'},{transform:`translate(${Math.cos(angle)*r}px,${Math.sin(angle)*r}px) scale(.2)`,opacity:0}],{duration:450,easing:'ease-out'}).onfinish=()=>part.remove();
  }
}
// Projeção ortográfica das 20 faces de um icosaedro regular.
const die=$('die'),pen=die.getContext('2d');
const phi=(1+Math.sqrt(5))/2, vertices=[],faces=[];
for(const a of [-1,1])for(const b of [-phi,phi])vertices.push([0,a,b],[a,b,0],[b,0,a]);
const sub=(a,b)=>a.map((v,i)=>v-b[i]);
const dot=(a,b)=>a.reduce((t,v,i)=>t+v*b[i],0);
const unit=a=>a.map(v=>v/Math.hypot(...a));
const cross=([a,b,c],[x,y,z])=>[b*z-c*y,c*x-a*z,a*y-b*x];
const adjacent=(i,j)=>Math.abs(Math.hypot(...sub(vertices[i],vertices[j]))-2)<.001;
for(let i=0;i<12;i++)for(let j=i+1;j<12;j++)for(let k=j+1;k<12;k++){
  if(adjacent(i,j)&&adjacent(i,k)&&adjacent(j,k))faces.push([i,j,k]);
}
function paintDie(value,enemy,t){
  const [a,b,c]=faces[value-1].map(i=>vertices[i]);
  const z=unit(a.map((v,i)=>v+b[i]+c[i])),x=unit(sub(b,c)),y=unit(cross(z,x));
  const rot=(u,v,r)=>[u*Math.cos(r)-v*Math.sin(r),u*Math.sin(r)+v*Math.cos(r)];
  const angle=(1-t)**2*Math.PI;
  const points=vertices.map(v=>{
    let X=dot(v,x),Y=dot(v,y),Z=dot(v,z);
    [Y,Z]=rot(Y,Z,angle*1.5);
    [X,Z]=rot(X,Z,angle*2);
    [X,Y]=rot(X,Y,angle);
    return [100+X*48,100+Y*48,Z];
  });
  pen.clearRect(0,0,200,200);
  faces.forEach((f,i)=>{
    const p=f.map(j=>points[j]);
    const normal=unit(cross(sub(p[1],p[0]),sub(p[2],p[0])));
    if(dot(normal,sub(p[0],[100,100,0]))*normal[2]<=0)return;
    const center=[0,1,2].map(d=>(p[0][d]+p[1][d]+p[2][d])/3);
    const light=19+center[2]*16-(center[1]-100)*.13;
    pen.fillStyle='hsl('+(value===20&&t===1?36:enemy?345:175)+' 79% '+light+'%)';
    pen.lineWidth=3;pen.strokeStyle='#ffdea1';
    pen.beginPath();p.forEach(([u,v])=>pen.lineTo(u,v));pen.closePath();pen.fill();pen.stroke();
    if(center[2]>1.46){
      pen.textAlign='center';pen.textBaseline='middle';pen.font='bold 44px monospace';
      pen.fillStyle='#06142a';pen.fillText(i+1,center[0],center[1]+4);
      pen.fillStyle='#fff9df';pen.fillText(i+1,center[0],center[1]+1);
    }
  });
}
async function rollDie(value,enemy,name){
  const box=$('dice');
  box.hidden=false;
  $('roller').textContent=name;
  box.classList.toggle('enemy',enemy);
  say(name+' • Rolando o D20…');
  const duration=enemy?240:450;
  if(!matchMedia('(prefers-reduced-motion: reduce)').matches){
    die.animate([{transform:'translateY(-10%) scale(.75)'},{transform:'translateY(5%) scale(1.08)'},{transform:'none'}],duration);
    for(let i=0;i<12;i++){
      paintDie(value,enemy,i/12);
      if(i%4===0)note(360+i*36,.045,125);
      await wait(duration/12);
    }
  }
  paintDie(value,enemy,1);
  note(value===20?960:540,.16,290);
}
function damageD20(enemy,roll,base,def,hp){
  if(roll<=(enemy?7:5))return 0;
  if(!enemy&&roll===20)return hp;
  const factor=enemy?(roll===20?1.45:.85):(roll<=9?1.2:1.5);
  return Math.max(1,Math.round(base*factor)-def);
}

async function strike(from,to){
  const units=[state.hero,...state.foes],a=units[from],b=units[to],roll=Math.floor(Math.random()*20)+1;
  let base=from?a.level*2+a.str*2:classes[choice][3]+(a.level-1)*(choice===2?3:2);
  if(!from&&choice===3&&a.hp*2<a.max)base*=2;
  const damage=damageD20(from!==0,roll,base,b.def,b.hp);
  await rollDie(roll,from!==0,a.name);
  const src=$('u'+from),dest=$('u'+to),r=dest.getBoundingClientRect(),p=src.getBoundingClientRect();
  const x=r.left+r.width/2,y=r.top+r.height*.55,dx=r.left-p.left;
  const color=from?'#ff6556':['#ffdf85','#db78ff','#52ffb6','#ff8a38'][choice];
  say(a.name+' • D20 → '+roll+(roll===20?(from?' • GOLPE FORTE!':' • GOLPE FATAL!'):''));
  src.style.zIndex=3;
  const ranged=from===2||(!from&&(choice===1||choice===2));
  const move='translateX('+(ranged?dx*.06:dx-Math.sign(dx)*p.width*.62)+'px)';
  src.animate([{transform:'none'},{transform:move,offset:.42},{transform:move,offset:.58},{transform:'none'}],{duration:460,easing:'ease-in-out'});
  if(ranged){
    const orb=document.createElement('div');
    orb.style.cssText=`position:absolute;left:${x-dx}px;top:${y}px;background:white;width:28px;height:10px;box-shadow:0 0 13px 8px ${color}`;
    $('stage').append(orb);
    orb.animate([{transform:'none'},{transform:'translateX('+dx+'px)'}],215).onfinish=()=>orb.remove();
  }
  note(240,.2,60);await wait(210);
  const lost=Math.min(b.hp,damage);b.hp-=lost;draw();
  if(damage){
    note(125,.32,24,'sawtooth');burst(x,y,color,roll===20?85:24);
    dest.animate([{filter:'brightness(5)',transform:'translateX('+Math.sign(dx)*15+'px)'},{filter:'none',transform:'none'}],230);
    $('stage').animate([0,6,-5,3,0].map(n=>({transform:'translate('+n+'px,'+(-n)+'px)'})),roll===20?400:170);
    const slash=document.createElement('div');
    slash.style.cssText=`position:absolute;left:${x-r.width*.7}px;top:${y}px;width:${r.width*1.4}px;height:5px;background:#fff;box-shadow:0 0 12px 5px ${color}`;
    $('stage').append(slash);
    slash.animate([{transform:'rotate(-48deg) scaleX(.1)'},{transform:'rotate(-48deg) scaleX(1)'},{opacity:0,transform:'rotate(-48deg) scaleX(1.2)'}],250).onfinish=()=>slash.remove();
  }
  const label=document.createElement('div');
  label.className='popup';label.textContent=roll===20&&!from?'FATAL!':damage?'−'+lost:'ERROU';
  label.style.cssText=`left:${x}px;top:${y}px;color:${damage?color:'white'}`;
  $('stage').append(label);
  label.animate([{transform:'translate(-50%,0)'},{transform:'translate(-50%,-100px)',opacity:0}],820).onfinish=()=>label.remove();
  await wait(roll===20?740:310);src.style.zIndex='';
}
async function turn(){
  if(locked||modal.open||!state)return;
  const s=state;
  locked=true;s.turns++;draw();
  await strike(0,s.target+1);
  const kill=!s.foes[s.target].hp;
  if(kill){
    s.kills++;s.coins++;save();
    s.target=s.foes.findIndex(f=>f.hp);
    if(s.target===-1)s.wins++;
  }
  for(let i=0;i<3&&s.hero.hp;i++)if(s.foes[i].hp)await strike(i+1,0);
  $('dice').hidden=true;
  locked=false;draw();
  if(!s.hero.hp)return report();
  if(kill&&s.kills%5===0){
    s.level++;
    for(const u of [s.hero,...s.foes])if(u.hp){
      u.level++;u.max+=10;u.hp+=10;if(u!==s.hero)u.str++;
    }
    draw();shop('level');return;
  }
  if(s.target===-1)victory();
  else say(kill?'Inimigo derrotado! +1 moeda':'Sua vez • Alvo: '+s.foes[s.target].name);
}
function victory(){
  show('Onda vencida!',`<p>Você venceu a onda ${state.wave}. Prepare-se para mais três inimigos.</p><div class="row"><button onclick="report()">Encerrar</button><button onclick="shop('win')">Loja</button><button class="gold" onclick="modal.close();nextWave()">Avançar</button></div>`,false);
}
function escapeWave(){
  if(locked)return;
  show('Fugir da onda?',`<p>Você mantém suas moedas e visita Yumi. A próxima onda será de nível ${Math.max(1,state.level-1)}.</p><div class="row"><button onclick="modal.close()">Voltar</button><button class="gold" onclick="flee()">Fugir</button></div>`,false);
}
function flee(){state.flees++;state.level=Math.max(1,state.level-1);shop('flee')}
function shop(context='turn',healed=0){
  if(locked||!state||!state.hero.hp)return;
  const s=state,h=s.hero,amount=Math.min(h.max-h.hp,h.max/2);
  const intro={turn:'A batalha está pausada.',win:'Onda '+s.wave+' vencida!',level:'Você subiu para o nível '+h.level+'!',flee:'Você escapou da onda.'};
  const hint=!amount?'Vida cheia.':s.coins<2?(s.coins?'Falta 1 moeda.':'Faltam 2 moedas.'):'Esta poção recupera '+amount+' PV.';
  show('Loja da Yumi',`<div class="counter"><img class="pose7" src="${sprites[7]}" height="128" alt="Yumi"><div><b>${intro[context]}</b><p>Vida ${h.hp}/${h.max} · ${s.coins} moedas</p><meter min="0" max="${h.max}" value="${h.hp}"></meter></div></div>
  <h3>Poção de cura · 2 moedas</h3>
  <div>Recupera até 50% da vida máxima.</div>
  <p role="status">${healed?'<strong>+'+healed+' PV</strong> · ':''}${hint}</p>
  <div class="row"><button id="buy" class="gold" ${s.coins<2||!amount?'disabled':''}>Comprar</button><button id="back">Voltar</button></div>`,false);
  $('buy').onclick=()=>{
    if(s.coins<2||!amount)return;
    s.coins-=2;h.hp+=amount;note(320,.4,1100);draw();shop(context,amount);
  };
  $('back').textContent=context==='flee'?'Nova onda':'Voltar';
  $('back').onclick=()=>{
    modal.close();
    if(context==='flee')nextWave();
    else if(s.target<0)victory();
    else say(healed?'Cura recebida • Sua vez':'Sua vez • Escolha o alvo');
  };
}
function pauseGame(){
  if(locked)return;
  show('Partida pausada',`<p>${classes[choice][0]} · Nível ${state.hero.level} · Turno ${state.turns+1}</p><div class="row"><button onclick="report()">Encerrar</button><button class="gold" onclick="modal.close()">Continuar</button></div>`,false);
}
function report(){
  const s=state;
  show(s.hero.hp?'Fim da partida':'Derrota',`<b id="player"></b><p>${classes[choice][0]} · Nível ${s.hero.level}</p>
  <p>Ondas vencidas · ${s.wins}<br>Abates · ${s.kills}<br>Turnos · ${s.turns}<br>Fugas · ${s.flees}<br>Moedas restantes · ${s.coins}</p>
  <div class="row"><button onclick="home()">Menu</button><button class="gold" onclick="home();choose()">Jogar de novo</button></div>`,false);
  $('player').textContent=s.hero.name;
}
function home(){state=null;modal.close();$('arena').hidden=true;document.body.className=''}
document.addEventListener('keydown',e=>{
  if(e.repeat||!state||locked||modal.open)return;
  if(e.key==='Escape')pauseGame();
  if(['1','2','3'].includes(e.key))target(+e.key-1);
  if(e.code==='Space'){e.preventDefault();turn()}
});
