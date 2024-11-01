function Table(option = {}) {
    const DEFAULT_OPTIONS = {
        id: 'table-container'
    }

    function handleValue(item, field) {
        if (item == null) {
            return item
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

    let id
    if (typeof option === "string") {
        id = option
    } else {
        const options = Object.assign({}, DEFAULT_OPTIONS, option)
        id = options.id
    }
    const idSelector = '#' + id
    let container = document.getElementById(id)
    if (container == null) {
        container = document.createElement('div')
        container.setAttribute('id', id)
        document.body.appendChild(container)
    }
    container.style.overflowX = 'hidden'
    const tableSuffix = '_table'
    const tableSelector = idSelector + tableSuffix
    const tableId = id + tableSuffix
    const searchFormId = id + '_s_form'
    let tableElement = document.querySelector(tableSelector)
    if (tableElement == null) {
        tableElement = document.createElement('table')
        tableElement.id = tableId
        tableElement.className = 'layui-hide'
        container.appendChild(tableElement)
    }
    let $table, table, form, select
    let queryObject = {}
    const http = NoahAjax.create()
    http.addResponseInterceptor((res) => {
        return res.data
    })

    const plugins = [
        {
            name: 'text-align',
            decorate: function (options) {
                const {
                    columns,
                    align = 'center'
                } = options
                for (let column of columns) {
                    if (!column.align) {
                        column.align = align
                    }
                }
            }
        },
        {
            name: 'value-handle',
            decorate: function (options) {
                const {columns} = options
                for (let column of columns) {
                    if (column.checkbox === true || (['radio', 'checkbox'].indexOf(column.type) > -1)) {
                        continue
                    }
                    const {field, render} = column
                    let templet
                    if (typeof render === 'function') {
                        templet = function (row) {
                            return render(handleValue(row, field), row, row.LAY_INDEX)
                        }
                    } else if (typeof render === 'string') {
                        templet = render
                    } else {
                        templet = function (row) {
                            const handledValue = field ? handleValue(row, field) : undefined
                            return handledValue == null ? '-' : handledValue
                        }
                    }
                    column.templet = templet
                }
            }
        },
        {
            name: "search",
            decorate: function (options) {
                let that = this
                const {searchable = true, showSearchBtn = true, columns = []} = options
                if (searchable === true) {
                    Object.assign(this, {
                        getSearchParam: function () {
                            return form.val(searchFormId)
                        },
                        resetSearchParam: function () {
                            form.val(searchFormId, {})
                        },
                        search() {
                            this.query(this.getSearchParam())
                        }
                    })
                    const destroy = this.destroy
                    this.destroy = function () {
                        if (this.searchContainer != null) {
                            this.searchContainer.remove()
                        }
                        destroy.call(this)
                    }
                    this.searchContainer = document.createElement('div')
                    this.searchContainer.className = 'search-block'
                    const formElement = document.createElement('form')
                    formElement.className = 'layui-form layui-row layui-col-space16'
                    formElement.setAttribute('lay-filter', searchFormId)
                    const searchColumns = columns.filter(item => item.field && item.searchable)
                    if (searchColumns.length > 0) {
                        const selectConfigs = []
                        for (let i = 0; i < searchColumns.length; i++) {
                            let searchColumn = searchColumns[i]
                            const itemContainer = document.createElement('div')
                            itemContainer.className = 'layui-col-md4'
                            const rowItem = document.createElement('div')
                            rowItem.className = 'layui-form-item layui-input-wrap'
                            rowItem.style.marginBottom = '0px'
                            const searchable = searchColumn.searchable
                            const field = searchColumn.field
                            const searchKey = searchable.key || field
                            const identify = "__" + searchKey
                            const labelElement = document.createElement('label')
                            labelElement.className = 'layui-form-label'
                            labelElement.style.width = '100px'
                            labelElement.innerText = searchColumn.title
                            let inputContainer = document.createElement('div')
                            inputContainer.className = 'layui-input-block'
                            let inputElement
                            if (searchable === true || searchable.type === 'input' || searchable.type == null) {
                                inputElement = document.createElement('input')
                                inputElement.className = 'layui-input'
                            } else if (searchable.type === 'select') {
                                if (typeof searchable.remote === 'object') {
                                    inputElement = document.createElement('div')
                                    inputElement.id = identify
                                    selectConfigs.push({
                                        elem: '#' + identify,
                                        name: searchKey,
                                        ...searchable.remote
                                    })
                                } else {
                                    inputElement = document.createElement('select')
                                    inputElement.setAttribute('lay-filter', identify)
                                    inputElement.setAttribute('lay-search', '')
                                    inputElement.setAttribute('name', searchKey)
                                    let data = searchable.options || []
                                    data.unshift({value: '', text: '请选择' + searchColumn.title})
                                    for (let d of data) {
                                        let op = document.createElement('option')
                                        op.value = d.value
                                        op.innerText = d.text
                                        inputElement.appendChild(op)
                                    }
                                }
                            } else if (searchable.type === 'date') {
                                inputElement = document.createElement('input')
                                inputElement.type = 'date'
                                inputElement.placeholder = '请选择' + searchColumn.title
                            }
                            inputElement.setAttribute('id', identify)
                            inputContainer.appendChild(inputElement)
                            rowItem.appendChild(labelElement)
                            rowItem.appendChild(inputContainer)
                            itemContainer.appendChild(rowItem)
                            formElement.appendChild(itemContainer)
                        }

                        if (showSearchBtn) {
                            const queryContainer = document.createElement('div')
                            const queryItem = document.createElement('div')
                            let className = 'layui-col-md4'
                            let offset = 0
                            const length = searchColumns.length
                            const mode = length % 3
                            if (mode === 1) {
                                offset = 4
                            } else if (mode === 0) {
                                offset = 8
                            }
                            if (offset > 0) {
                                className += ' layui-col-md-offset' + offset
                            }
                            queryContainer.className = className
                            queryItem.className = 'layui-form-item'
                            queryItem.style.textAlign = 'center'
                            queryItem.style.marginBottom = '0px'
                            const queryBtn = document.createElement('button')
                            queryBtn.className = 'layui-btn layui-btn-normal layui-btn-sm'
                            queryBtn.setAttribute('lay-filter', tableId)
                            queryBtn.setAttribute('lay-submit', '')
                            queryBtn.setAttribute('type', 'submit')
                            form.on(`submit(${tableId})`, function (data) {
                                that.search()
                                return false
                            })
                            queryBtn.innerText = '查询'
                            const resetBtn = document.createElement('button')
                            resetBtn.className = 'layui-btn layui-btn-normal layui-bg-red layui-btn-sm'
                            resetBtn.innerText = '重置'
                            resetBtn.style.marginLeft = '8px'
                            resetBtn.setAttribute('type', 'reset')
                            queryItem.appendChild(queryBtn)
                            queryItem.appendChild(resetBtn)
                            queryContainer.appendChild(queryItem)
                            formElement.appendChild(queryContainer)
                        }
                        this.searchContainer.appendChild(formElement)
                        container.insertBefore(this.searchContainer, this.element)
                        if (selectConfigs.length > 0) {
                            for (let selectConfig of selectConfigs) {
                                const {
                                    elem,
                                    method = 'GET',
                                    url,
                                    intValue = '',
                                    name,
                                    searchKey = 'searchKey',
                                    remote = true,
                                    parseData = function (res) {
                                        return res.data
                                    },
                                    valueKey = 'value',
                                    nameKey = 'name',
                                    where = {},
                                } = selectConfig
                                select.render({
                                    elem,
                                    url,
                                    where,
                                    name,
                                    intValue,
                                    searchKey,
                                    valueKey,
                                    nameKey,
                                    remote,
                                    parseData
                                })
                            }
                        }
                    }
                }
            }
        },
        {
            name: 'toolbar-buttons',
            decorate: function (config) {
                // 已设置toolbar的不处理
                if (!config.toolbar) {
                    let that = this
                    const toolbarSuffix = '_toolbar'
                    const toolbarSelector = idSelector + toolbarSuffix
                    let toolbarElem = document.createElement('script')
                    toolbarElem.type = 'text/html'
                    toolbarElem.id = id + toolbarSuffix
                    document.body.appendChild(toolbarElem)
                    const buttons = config.buttons
                    if (buttons && buttons.length > 0) {
                        const btnContainer = document.createElement('div')
                        btnContainer.className = 'layui-btn-container'
                        let index = 0
                        const eventStore = {}
                        for (let button of buttons) {
                            const btn = document.createElement('button');
                            btn.classList.add('layui-btn')
                            const type = button.type
                            if (type != null) {
                                btn.classList.add('layui-btn-' + type)
                            }
                            const size = button.size
                            if (size != null) {
                                btn.classList.add('layui-btn-' + size)
                            }
                            btn.innerText = button.text
                            const eventName = 'toolbar_e_' + index++
                            btn.setAttribute('lay-event', eventName)
                            if (typeof button.onclick === 'function') {
                                eventStore[eventName] = button.onclick
                            }
                            btnContainer.appendChild(btn)
                        }
                        table.on(`toolbar(${tableId})`, function (target) {
                            const event = target.event
                            const eventFunction = eventStore[event]
                            if (typeof eventFunction === 'function') {
                                eventFunction.call(that)
                            }
                        })
                        toolbarElem.appendChild(btnContainer)
                    }
                    config.toolbar = toolbarSelector
                }
            }
        }
    ]

    Object.assign(this, {
        container,
        element: tableElement,
        registerPlugin(plugin) {
            plugins.push(plugin)
        },
        render: function (config) {
            if (!layui) {
                console.error('layui未加载')
                return
            }
            let that = this
            // 检查是否已经扩展过模块，避免重复扩展
            if (!layui.selectInput) {
                // 扩展模块
                layui.extend({
                    selectInput: '/components/layui/exts/selectInput/selectInput'
                })
            }
            layui.use(function () {
                table = layui.table
                form = layui.form
                select = layui.selectInput
                for (let plugin of plugins) {
                    if (plugin && typeof plugin.decorate === 'function') {
                        plugin.decorate.call(that, config)
                    }
                }
                const {
                    height = 'full-0',
                    toolbar,
                    defaultToolbar = ['filter', 'exports'],
                    data,
                    columns = [],
                    url,
                    method = 'GET',
                    contentType = 'application/x-www-form-urlencoded',
                    pageSize = 10,
                    pagination = true,
                    pageSizeList = [5, 10, 20, 50, 100],
                    rowEvents = {},
                    checkbox = false
                } = config
                if (checkbox === true) {
                    if (!columns.some(item => item.checkbox === true)) {
                        columns.unshift({
                            checkbox: true
                        })
                    }
                }
                let baseConfig = {
                    height,
                    toolbar,
                    elem: tableSelector,
                    defaultToolbar,
                    method,
                    url,
                    contentType,
                    page: pagination,
                    limit: pageSize,
                    limits: pageSizeList,
                    data,
                    text: {
                        none: '暂无数据'
                    },
                    cols: [columns],//工具按钮用哪个容器
                    even: false
                }
                if (rowEvents) {
                    table.on(`tool(${tableId})`, function (target) {
                        const event = target.event
                        const eventFunction = rowEvents[event]
                        if (typeof eventFunction === 'function') {
                            const data = target.data
                            eventFunction.call(that, target, data, target.index)
                        }
                    })
                }
                $table = table.render(Object.assign(baseConfig, {
                    where: queryObject,
                    request: {
                        pageName: 'page',
                        limitName: 'size'
                    },
                    response: {
                        statusName: 'code',
                        statusCode: 0,
                        msgName: 'msg',
                        countName: 'total',
                        dataName: 'data'
                    }
                }))
                form.render()
            })
        },
        query(param) {
            queryObject = param
            $table.reload({
                where: queryObject
            })
        },
        getSelections() {
            return table.checkStatus(tableId)
        },
        reload() {
            $table.reload()
        }
    })
}
