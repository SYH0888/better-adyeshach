> ## 命令
> ### 参数说明
> 必选：`{...}`
>
> 可选：`[...]`
>
> ### 重载配置
>
> ```shell
> /better-adyeshach:b-ady reload
> ```
>
> ### 创建私有 NPC
> #### type: `String`
> #### id: `String`
>
> ```shell
> /better-adyeshach:b-ady npc create {player} {type} {id}
> ```
>
> ### 移除私有 NPC
> #### id: `String`
>
> ```shell
> /better-adyeshach:b-ady npc remove {player} {id}
> ```
>
> ### 插入私有 NPC 头衔
> #### id: `String`
> #### content: `String`
>
> ```shell
> /better-adyeshach:b-ady title insert {player} {id} {content}
> ```
>
> ### 移除私有 NPC 头衔
> #### id: `String`
> #### content: `String`
>
> ```shell
> /better-adyeshach:b-ady title remove {player} {id} {content}
> ```
>
> ### 替换私有 NPC 头衔
> #### id: `String`
> #### content: `String`
> #### replacement: `String`
>
> ```shell
> /better-adyeshach:b-ady title replace {player} {id} {content} {replacement}
> ```
>
> ### 清除私有 NPC 头衔
> #### id: `String`
>
> ```shell
> /better-adyeshach:b-ady title clear {player} {id}
> ```
