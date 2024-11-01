/*!
 * selectInput v1.0
 * author JerryZst
 * qq 1309579432
 * Date: 2020/8/12 0007
 */
layui.define(['jquery'], function (exports) {
    var $ = layui.jquery;
    var _MOD = 'selectInput';
    var selectedCss = 'layui-form-selected';
    var upCss = 'layui-form-selectup';
    var selectInputClass = 'selectInput';
    var x, y;
    // 加载全局鼠标位置
    $(document).mousemove(function (e) {
        x = e.pageX;
        y = e.pageY;
    });
    function handleValue(item, field) {
        if (item == null) {
            return item
        }
        if (!field) {
            return null
        }
        let result = item
        let farr = field.split(".")
        let f
        while ((f = farr.shift()) !== undefined) {
            if (result == null) {
                break;
            }
            if (f) {
                result = result[f]
            }
        }
        return result
    }

    function valueChanged (_this, ext, isInput) {
        var $item = $(ext);
        var components = _this.getComponents();
        var obj = {
            elem: $item,  //当前item的dom
            data: isInput ? $item.val() : $item.attr('lay-value'),
            id: $(this).id // 当前item索引
        }
        if (!isInput) {
            components.$inputValElem.val(obj.data)
            _this._selectedText = $item.text()
        }
        return $.extend(obj, ext);
    }
    var selectInput = function (opt) {
        this.version = 'selectInput-1.0';
        this.tmpId = new Date().getTime();
        this._input = 'input-' + this.tmpId;
        this._inputVal = 'inputVal-' + this.tmpId;
        this._options = 'dl-' + this.tmpId;
        this._class = 'dd' + this.tmpId;
        this._selectedText = ''
        // 配置项
        this.options = $.extend(true, {
            method: 'GET',
            data: [],
            remote: true,
            parseData: res => {
                if (res.data) {
                    return res.data
                }
                return res
            }
        }, opt);
        this.init();  // 初始化
        this.bindEvents();  // 绑定事件
    };
    selectInput.prototype.request = function (data, show) {
        var that = this;
        var options = that.options;
        var searchKey = options.searchKey || 'searchKey'
        if (!options.where) options.where = {};
        var where = Object.assign({}, options.where, { [searchKey]: data})
        $.ajax({
            url: options.url,
            data: options.contentType && options.contentType.indexOf('application/json') === 0 ? JSON.stringify(where) : where,
            headers: options.headers,
            type: options.method,
            dataType: 'json',
            contentType: options.contentType,
            success: function (res) {
                var data = options.parseData ? options.parseData(res) : res;
                that.renderData(data);
                if (show) {
                    $('#' + that._options).css({"display": "block"});
                }
                options.done && options.done(res.data, 1);
            },
            error: function (xhr) {
                return options.error ? options.error({
                    msg: xhr.statusText,
                    xhr: xhr
                }) : console.error(xhr.statusText);
            }
        });
    }
    /**
     * 初始化数据层
     */
    selectInput.prototype.init = function () {
        var that = this;
        var options = this.options;
        //var components = this.getComponents();
        this.renderSelect()
        // 渲染数据
        // 直接赋值模式
        if (!options.remote) {
            if (options.data.length > 0) {
                that.renderData(options.data);
            }
        } else {
            if (options.url) {
                that.request(null)
            }
        }
    };


    /** 获取各个组件 */
    selectInput.prototype.getComponents = function () {
        var that = this;
        var $elem = $(that.options.elem);
        var filter = $elem.attr('lay-filter');
        if (!filter) {
            filter = that.options.elem.substring(1);
            $elem.attr('lay-filter', filter);
        }
        return {
            $elem: $elem,  // 容器
            filter: filter, // 容器的lay-filter
            $inputElem: $('#' + this._input),
            $inputValElem: $('#' + this._inputVal),
            $dlElem: $('#' + this._options)
        };
    };
    /**
     * 加载input
     */
    selectInput.prototype.renderInput = function () {
        var options = this.options;
        var placeholder = options.placeholder ? options.placeholder : '请输入内容';
        var initValue = options.initValue ? options.initValue : '';
        return '<input type="text" value="' + initValue + '"  id="' + this._input + '" autocomplete="off" placeholder="' + placeholder + '"  class="layui-input">';
    };
    /**
     * 加载value input
     */
    selectInput.prototype.renderValueInput = function () {
        var options = this.options;
        var name = options.name ? options.name : this.version + this.tmpId;
        var initValue = options.initValue ? options.initValue : '';
        return '<input type="text" value="' + initValue + '"  name="' + name + '"  id="' + this._inputVal + '" style="display: none">';
    };

    /**
     * 加载主体内容
     * @param data
     */
    selectInput.prototype.renderSelect = function (data) {
        var _input = this.renderInput();
        var _valueInput = this.renderValueInput();
        var components = this.getComponents();
        var body = $('<div class="layui-form-selectInput"></div>')
        var dl = $('<dl id="' + this._options+'" class="layui-anim layui-anim-upbit ' + selectInputClass + '" style=""></dl>')
        body.append(dl)
        components.$elem.append(_valueInput, _input, body);
        if (data) {
            this.renderData(data)
        }
    };

    /**
     * 加载主体内容
     * @param data
     */
    selectInput.prototype.renderData = function (data) {
        var components = this.getComponents();
        var that = this
        if (!data) data = [];
        var dl = components.$dlElem;
        dl.html('')
        if (data.length > 0) {
            var {
                nameKey = 'name',
                valueKey = 'value'
            } = this.options
            for (var i = 0; i < data.length; i++) {
                var item = data[i];
                dl.append($('<dd lay-value="' + handleValue(item, valueKey) + '" class="' + this._class + '">' + handleValue(item, nameKey) + '</dd>'))
            }
        } else {
            var contentHtml = '<p class="layui-select-none">无数据</p>';
            dl.append($(contentHtml))
        }
        // select 选择事件
        $('.' + this._class).off('click').on('click', function () {
            // 执行我们的正常的操作
            components.$inputElem.val($(this).text());
            //$(this).parent().parent().removeClass(selectedCss + ' ' + upCss);
            $(this).parent().css({"display": "none"});
            layui.event.call(this, _MOD, 'itemSelect(' + components.filter + ')', valueChanged(that, this));
        });

    };


    /**
     * 绑定事件
     */
    selectInput.prototype.bindEvents = function () {
        var that = this;
        var components = this.getComponents();
        var debounceDelay = this.options.debounceDelay || 600
        var callback = layui.debounce(function() {
            // 执行我们的正常的操作
            var value = $(this).val();
            if (!that.options.remote) {
                if (value !== '' && value !== null && value !== undefined) {
                    $(this).next().addClass(selectedCss + ' ' + upCss);
                    $(this).next().find("dl").css({"display": "block"});
                    var dl = $(this).next().find("dl").children();
                    var j = -1;
                    for (var i = 0; i < dl.length; i++) {
                        if (dl[i].innerHTML.indexOf(value) <= -1) {
                            dl[i].style.display = "none";
                            j++;
                        } else {
                            dl[i].style.display = "block";
                        }
                        if (j === (dl.length - 1)) {
                            $(this).next().find("dl").css({"display": "none"});
                        }
                    }
                } else {
                    //$(this).next().removeClass(selectedCss + ' ' + upCss);
                    $(this).next().find("dl").css({"display": "none"});
                }
            } else if (that.options.remote) {
                // 远程执行搜索
                that.request(value, true)
            }
            layui.event.call(this, _MOD, 'itemInput(' + components.filter + ')', valueChanged(that, this, true));
        }, debounceDelay)
        // 绑定input输入事件
        components.$inputElem.off('input propertychange').on('input propertychange', function () {
            callback.call(this)
        });

        // 绑定input光标消失事件
        components.$inputElem.off('blur').on('blur', function () {
            var inputText = components.$inputElem.val();
            if (inputText !== that._selectedText) {
                components.$inputElem.val('')
                components.$inputValElem.val('')
                that._selectedText = ''
            }
            var elem = $(this).next().find('dl');
            var y1 = elem.offset().top;  //div上面两个的点的y值
            var y2 = y1 + elem.height();//div下面两个点的y值
            var x1 = elem.offset().left;  //div左边两个的点的x值
            var x2 = x1 + elem.width();  //div右边两个点的x的值
            if (x < x1 || x > x2 || y < y1 || y > y2) {
                //$(this).next().removeClass(selectedCss + ' ' + upCss);
                elem.hide()
            }
        });
    };

    /**
     * 监听事件
     * @param events
     * @param callback
     * @returns {*}
     */
    selectInput.prototype.on = function (events, callback) {
        return layui.onevent.call(this, _MOD, events, callback);
    };

    /**
     * 获取选中的value值
     * @param data
     * @returns {*}
     */
    selectInput.prototype.getValue = function (data) {
        var components = this.getComponents();
        return components.$inputValElem.val();
    };

    /** 外部方法 */
    var iS = {
        /* 渲染 */
        render: function (options) {
            return new selectInput(options);
        },
        /* 事件监听 */
        on: function (events, callback) {
            return layui.onevent.call(this, _MOD, events, callback);
        }
    };
    exports(_MOD, iS);
});