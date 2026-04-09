from utils.opnet_obj import OPNETObj, OPNETNode, OPNETLink

PREFIX_EMA_OBJ_COUNT = 6
SUFFIX_EMA_OBJ_COUNT = 5
PREFIX_EMA_PRG_COUNT = 5


class GlobalCount:
    node_count = 0
    link_count = 0

    opnet_node_list = []
    opnet_link_list = []

    opnet_node_name_to_id = {}

    # for ema
    ema_prg_count = 0
    ema_obj_count = 0

    OBJ_ATTR_PROS_id = 0

    @classmethod
    def node_inc(cls, inc):
        cls.node_count += inc
    
    @classmethod
    def link_inc(cls, inc):
        cls.link_count += inc
    
    @classmethod
    def get_node_count(cls):
        return cls.node_count
    
    @classmethod
    def get_link_count(cls):
        return cls.link_count

    # for ema
    @classmethod
    def init(cls, node_et, link_et):
        cls.link_inc(len(link_et))
        cls.node_inc(len(node_et))

        # 1 for set app josn path
        cls.ema_prg_count = PREFIX_EMA_PRG_COUNT + cls.link_count * 2 + 1 
        cls.ema_obj_count = PREFIX_EMA_OBJ_COUNT + cls.node_count + cls.link_count * 3 + 1 + SUFFIX_EMA_OBJ_COUNT

        ema_obj_id = PREFIX_EMA_OBJ_COUNT
        ema_prg_id = PREFIX_EMA_PRG_COUNT + 1

        # init ema_obj_list
        for i in range(cls.node_count):
            cls.opnet_node_list.append(OPNETNode(ema_obj_id, node_et[i]))
            cls.opnet_node_name_to_id[node_et[i].attrib['name']] = ema_obj_id
            ema_obj_id += 1
        
        # skip OBJ_ATTR_PROPS
        cls.OBJ_ATTR_PROS_id = ema_obj_id
        ema_obj_id += 1
        
        for i in range(cls.link_count):
            cls.opnet_link_list.append(OPNETLink(ema_obj_id, ema_prg_id, link_et[i]))
            ema_obj_id += 3
            ema_prg_id += 2
        
        for item in cls.opnet_link_list:
            item.srcNode_id = cls.opnet_node_name_to_id[item.srcNode]
            item.destNode_id = cls.opnet_node_name_to_id[item.destNode]

    @classmethod
    def get_prg_count(cls):
        return cls.ema_prg_count
    
    @classmethod
    def get_obj_count(cls):
        return cls.ema_obj_count