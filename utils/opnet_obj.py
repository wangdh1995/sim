from enum import Enum

EMA_OBJ_CREATE_FIX = 'Ema_Object_Create (model_id, OBJ_NT_SUBNET_FIX);'
EMA_OBJ_CREATE_LINK = 'Ema_Object_Create (model_id, OBJ_NT_PTDUP_LINK);'
EMA_OBJ_CREATE_POS = 'Ema_Object_Create (model_id, OBJ_NT_POS);'
EMA_OBJ_CREATE_ATTR_PROPS = 'Ema_Object_Create (model_id, OBJ_ATTR_PROPS);'

class OPNETObj:
    class ObjClass(Enum):
        NODE = 1
        LINK = 2

    def __init__(self, obj_class: ObjClass):
        self.obj_class = obj_class

class OPNETNode(OPNETObj):
    def __init__(self, ema_obj_id: int, node_et):
        super().__init__(OPNETObj.ObjClass.NODE)
        self.ema_obj_id = ema_obj_id

        self.node_et = node_et

        self.attr_dir = {}
        # <node name="node_0" model="ethernet_wkstn" ignore_questions="true" min_match_score="strict matching">
		# 	<attr name="x position" value="54.1"/>
		# 	<attr name="y position" value="41.7"/>
		# 	<attr name="icon name" value="wkstn"/>
		# 	<attr name="doc file" value=""/>
		# 	<attr name="tooltip" value="Ethernet Workstation"/>
		# 	<attr name="creation source" value="Object Palette"/>
		# 	<attr name="creation timestamp" value="09:18:26 Oct 16 2023"/>
		# 	<attr name="creation data" value=""/>
		# </node>
        self.attr_dir['name'] = self.node_et.attrib['name']
        self.attr_dir['model'] = self.node_et.attrib['model']
        self.attr_dir['x position'] = self.node_et.find('attr[@name="x position"]').attrib['value']
        self.attr_dir['y position'] = self.node_et.find('attr[@name="y position"]').attrib['value']
        self.attr_dir['icon name'] = self.node_et.find('attr[@name="icon name"]').attrib['value']
        self.attr_dir['doc file'] = self.node_et.find('attr[@name="doc file"]').attrib['value']
        self.attr_dir['tooltip'] = self.node_et.find('attr[@name="tooltip"]').attrib['value']

    

class OPNETLink(OPNETObj):
    def __init__(self, ema_obj_id: int, ema_prg_id: int, link_et):
        super().__init__(OPNETObj.ObjClass.LINK)
        self.ema_obj_id = ema_obj_id
        self.ema_pos_1_id = ema_obj_id + 1
        self.ema_pos_2_id = ema_obj_id + 2
        self.ema_prg_1_id = ema_prg_id
        self.ema_prg_2_id = ema_prg_id + 1

        self.link_et = link_et

        self.attr_dir = {}
        # <link name="node_0 &lt;-&gt; node_1" model="100BaseT" class="duplex" srcNode="node_0" destNode="node_1" ignore_questions="true" min_match_score="strict matching">
		# 	<attr name="transmitter a" value="node_0.hub_tx_0_0"/>
		# 	<attr name="receiver a" value="node_0.hub_rx_0_0"/>
		# 	<attr name="transmitter b" value="node_1.eth_port_tx_02"/>
		# 	<attr name="receiver b" value="node_1.eth_port_rx_02"/>
		# 	<attr name="doc file" value=""/>
		# 	<attr name="tooltip" value="Ethernet 100BaseT"/>
		# 	<attr name="creation source" value="Object Palette"/>
		# 	<attr name="creation timestamp" value="00:09:11 Oct 22 2023"/>
		# 	<attr name="creation data" value=""/>
		# 	<attr name="right-angled" value="disabled"/>
		# 	<attr name="arrowheads" value="head and tail"/>
		# 	<attr name="color" value="#850000"/>
		# 	<attr name="line style" value="solid"/>
		# 	<attr name="symbol" value="none"/>
		# 	<attr name="thickness" value="1"/>
		# 	<attr name="polyline.count" value="2"/>
		# 	<attr name="polyline [0].x" value="54.8944"/>
		# 	<attr name="polyline [0].y" value="42.2265"/>
		# 	<attr name="polyline [1].x" value="76.0077"/>
		# 	<attr name="polyline [1].y" value="40.1152"/>
		# </link>
        self.attr_dir['name'] = self.link_et.attrib['name']
        self.attr_dir['model'] = self.link_et.attrib['model']
        self.attr_dir['transmitter a'] = self.link_et.find('attr[@name="transmitter a"]').attrib['value']
        self.attr_dir['receiver a'] = self.link_et.find('attr[@name="receiver a"]').attrib['value']
        self.attr_dir['transmitter b'] = self.link_et.find('attr[@name="transmitter b"]').attrib['value']
        self.attr_dir['receiver b'] = self.link_et.find('attr[@name="receiver b"]').attrib['value']
        self.attr_dir['doc file'] = self.link_et.find('attr[@name="doc file"]').attrib['value']
        self.attr_dir['tooltip'] = self.link_et.find('attr[@name="tooltip"]').attrib['value']
        self.attr_dir['line style'] = self.link_et.find('attr[@name="line style"]').attrib['value']
        self.attr_dir['symbol'] = self.link_et.find('attr[@name="symbol"]').attrib['value']
        self.attr_dir['thickness'] = self.link_et.find('attr[@name="thickness"]').attrib['value']
        self.attr_dir['polyline [0].x'] = self.link_et.find('attr[@name="polyline [0].x"]').attrib['value']
        self.attr_dir['polyline [0].y'] = self.link_et.find('attr[@name="polyline [0].y"]').attrib['value']
        self.attr_dir['polyline [1].x'] = self.link_et.find('attr[@name="polyline [1].x"]').attrib['value']
        self.attr_dir['polyline [1].y'] = self.link_et.find('attr[@name="polyline [1].y"]').attrib['value']

        self.srcNode = self.link_et.attrib['srcNode']
        self.destNode = self.link_et.attrib['destNode']

    