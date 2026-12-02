-- AI 对话消息增加业务对话类型，用于管理端对话详情展示。
alter table cook_ai_messages
    add column conversation_type varchar(30) default null comment '对话类型：diet_advice/calorie_query/nutrition_analysis' after model_id;
