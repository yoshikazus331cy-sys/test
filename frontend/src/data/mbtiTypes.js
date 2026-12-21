// MBTI の 16 タイプ一覧。
// コード・日本語名・グループ・ひとこと説明を1か所にまとめておくことで、
// プルダウンの選択肢やタイプカードの表示で同じデータをそのまま使える。
export const MBTI_TYPES = [
  { code: 'INTJ', label: '建築家', group: '分析家', description: '戦略的に考え、高い目標に向けて計画的に進むタイプ' },
  { code: 'INTP', label: '論理学者', group: '分析家', description: '好奇心旺盛で、仕組みや理論を深く探究するタイプ' },
  { code: 'ENTJ', label: '指揮官', group: '分析家', description: '決断力があり、目標達成に向けて周りを導くタイプ' },
  { code: 'ENTP', label: '討論者', group: '分析家', description: '柔軟な発想で新しいアイデアや議論を楽しむタイプ' },
  { code: 'INFJ', label: '提唱者', group: '外交官', description: '静かな信念を持ち、人の気持ちや意味を大切にするタイプ' },
  { code: 'INFP', label: '仲介者', group: '外交官', description: '理想や思いやりを大切にし、共感力が高いタイプ' },
  { code: 'ENFJ', label: '主人公', group: '外交官', description: '周囲を励まし、人とのつながりを育てるのが得意なタイプ' },
  { code: 'ENFP', label: '広報運動家', group: '外交官', description: '明るく前向きで、可能性やワクワクを広げるタイプ' },
  { code: 'ISTJ', label: '管理者', group: '番人', description: '責任感が強く、事実とルールを大切にする堅実なタイプ' },
  { code: 'ISFJ', label: '擁護者', group: '番人', description: '細やかな気配りで、身近な人を丁寧に支えるタイプ' },
  { code: 'ESTJ', label: '幹部', group: '番人', description: '秩序や段取りを重んじ、物事をきっちり進めるタイプ' },
  { code: 'ESFJ', label: '領事', group: '番人', description: '協調性が高く、周囲の調和や安心感を大切にするタイプ' },
  { code: 'ISTP', label: '巨匠', group: '探検家', description: '冷静に状況を見極め、実践的に工夫するのが得意なタイプ' },
  { code: 'ISFP', label: '冒険家', group: '探検家', description: '感性が豊かで、自分らしい表現や今この瞬間を大切にするタイプ' },
  { code: 'ESTP', label: '起業家', group: '探検家', description: '行動力があり、変化を楽しみながら素早く動くタイプ' },
  { code: 'ESFP', label: 'エンターテイナー', group: '探検家', description: '場の雰囲気を明るくし、周囲と一緒に楽しむタイプ' },
]

// タイプコード（例：'INFP'）から該当するタイプの情報を探す。見つからなければ null を返す
export function findMbtiType(code) {
  return MBTI_TYPES.find((type) => type.code === code) ?? null
}
